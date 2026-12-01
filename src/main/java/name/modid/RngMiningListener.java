package name.modid;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Core REx mining engine:
 * - 573m multi-layer On-Exposure generation with 20m transition zones
 * - Ionized & Spectral variant rolling + in-world persistence
 * - 7 Batch AoE pickaxe abilities
 * - Authentic REx Exotic+ Tier-ONLY Spawn Effects, Sounds & 10-second Top-Center Spawn Message
 *   (never triggered by variants, never reveals the ore name or coordinates!)
 */
public class RngMiningListener {

    public static final int SURFACE_Y = 62;
    public static final int MIN_MINE_Y = -511;
    public static final int NATURA_MIN_MINE_Y = -1199;

    public static int getMinMineY(net.minecraft.world.World world) {
        return world != null && world.getRegistryKey().equals(ItemTeleport.NATURA_KEY) ? NATURA_MIN_MINE_Y : MIN_MINE_Y;
    }
    private static final float BASE_CAVE_CHANCE = 1.0f / 75.0f;
    private static final Direction[] DIRECTIONS = Direction.values();

    private static final int[][] EIGHT_DIRECTIONS = {
            {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1},
            {1, 0, 1}, {1, 0, -1}, {-1, 0, 1}, {-1, 0, -1}
    };

    private static final java.util.Map<UUID, Integer> STREAK_COUNT = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<UUID, Long> STREAK_LAST_MS = new java.util.concurrent.ConcurrentHashMap<>();

    private static float updateAndGetStreakMult(UUID playerId) {
        long now = System.currentTimeMillis();
        long prev = STREAK_LAST_MS.getOrDefault(playerId, 0L);
        int streak = (now - prev <= 4000L) ? Math.min(50, STREAK_COUNT.getOrDefault(playerId, 0) + 1) : 1;
        STREAK_COUNT.put(playerId, streak);
        STREAK_LAST_MS.put(playerId, now);
        // Up to +25% Layer Luck at 50x streak
        return 1.0f + (streak * 0.005f);
    }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (world.isClient()) return;
            if (!ItemTeleport.isMiningDimension(world)) return;

            ServerWorld serverWorld = (ServerWorld) world;
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
            boolean isNatura = serverWorld.getRegistryKey().equals(ItemTeleport.NATURA_KEY);

            ItemStack tool = serverPlayer.getMainHandStack();
            if (!(tool.getItem() instanceof LunaPickaxe pickaxe)) return;

            Block brokenBlock = state.getBlock();
            boolean wasUnrevealed = state.isOf(ModBlocks.UNREVEALED_ROCK);
            OreRegistry.OreDefinition brokenOre = wasUnrevealed ? null : OreRegistry.getByBlock(brokenBlock);
            if (!wasUnrevealed && brokenOre == null) return;

            Random random = serverWorld.getRandom();
            OreInventoryState inventory = OreInventoryState.get(serverWorld.getServer());
            UUID playerId = serverPlayer.getUuid();
            long minedBefore = inventory.getBlocksMined(playerId);

            MiningMastery mastery = MiningMastery.forBlocks(minedBefore);
            float streakMult = updateAndGetStreakMult(playerId);

            ServerEventManager.ServerEventType activeEvent = ServerEventManager.getActiveEvent();
            float personalLuck = LunaPlayerQoL.getLuckMultiplier(playerId);
            float effectiveLayerLuck = pickaxe.layerLuck * activeEvent.getLayerLuckMult()
                    * personalLuck * LunaPlayerQoL.getGearLayerLuckBonus(serverPlayer)
                    * mastery.layerLuckMult * streakMult;
            float effectiveVariantLuck = activeEvent.getVariantLuckMult()
                    * LunaPlayerQoL.getGearVariantLuckBonus(serverPlayer)
                    * mastery.variantLuckMult;

            OreVariant brokenVariant;
            if (wasUnrevealed) {
                OreRegistry.RolledOre rolled = rollForDimension(
                        isNatura, random, MineLayer.depthFromY(pos.getY()), effectiveLayerLuck, effectiveVariantLuck);
                brokenOre = rolled.ore();
                brokenVariant = rolled.variant();
            } else {
                brokenVariant = RngOreBlock.getVariant(state);
            }

            inventory.addOre(playerId, brokenOre.id(), brokenVariant, 1);

            Set<BlockPos> minedPositions = new HashSet<>();
            minedPositions.add(pos.toImmutable());

            // Pickaxe AoE passive proc
            if (pickaxe.explosionType > 0 && random.nextFloat() < pickaxe.procRate) {
                List<BlockPos> targets = collectAoETargets(pickaxe.explosionType, pos, serverPlayer.getHorizontalFacing());
                if (!targets.isEmpty()) {
                    executeBatchAoE(
                            serverWorld, serverPlayer, inventory, targets, pos,
                            effectiveLayerLuck, effectiveVariantLuck, minedPositions
                    );
                }
            }

            int minY = getMinMineY(serverWorld);
            // On-Exposure: collect unique unrevealed neighbors around all mined blocks
            Set<BlockPos> toReveal = new HashSet<>();
            for (BlockPos mined : minedPositions) {
                for (Direction dir : DIRECTIONS) {
                    BlockPos neighbor = mined.offset(dir);
                    if (neighbor.getY() > SURFACE_Y || neighbor.getY() < minY) continue;
                    if (serverWorld.getBlockState(neighbor).isOf(ModBlocks.UNREVEALED_ROCK)) {
                        toReveal.add(neighbor.toImmutable());
                    }
                }
            }

            // Reveal each newly exposed block
            for (BlockPos revealPos : toReveal) {
                int depth = MineLayer.depthFromY(revealPos.getY());
                OreRegistry.RolledOre rolled = rollForDimension(
                        isNatura, random, depth, effectiveLayerLuck, effectiveVariantLuck);
                serverWorld.setBlockState(
                        revealPos,
                        rolled.ore().block().withVariant(rolled.variant()),
                        Block.NOTIFY_LISTENERS
                );
                // Strictly Tier-based (Exotic+ ONLY), never triggered by variants!
                if (rolled.ore().tier().hasSpawnAnnouncement()) {
                    triggerTierSpawnEffects(serverWorld, serverPlayer, rolled.ore(), revealPos);
                }
            }

            // Cave generation roll (Creative Luck Pickaxe NEVER spawns caves to avoid flooding 20,000+ rare blocks!)
            if (pos.getY() <= SURFACE_Y - 3 && pickaxe != ModPickaxes.CREATIVE_PICKAXE && pickaxe.tier < 99) {
                float caveChance = BASE_CAVE_CHANCE * activeEvent.getCaveSpawnMult()
                        * LunaPlayerQoL.getGearCaveSpawnBonus(serverPlayer);
                if (random.nextFloat() < caveChance) {
                    float effectiveCaveTypeLuck = pickaxe.caveTypeLuck * activeEvent.getCaveTypeMult();
                    float effectiveCaveOreLuck = pickaxe.caveOreLuck * personalLuck
                            * LunaPlayerQoL.getGearCaveOreLuckBonus(serverPlayer) * mastery.caveLuckMult;
                    CaveType caveType = CaveType.rollCaveType(random, effectiveCaveTypeLuck);
                    CaveGenerator.generateCave(
                            serverWorld, serverPlayer, pos, caveType,
                            effectiveCaveOreLuck, effectiveVariantLuck
                    );
                }
            }

            // Mine Capacity tracking & automatic Mine Reset
            recordExcavation(serverWorld, pos, minedPositions.size());

            checkMiningMilestones(serverWorld, serverPlayer, minedBefore, inventory.getBlocksMined(playerId));
            ModNetworking.syncPlayerOres(serverPlayer);
        });
    }

    private static OreRegistry.RolledOre rollForDimension(
            boolean isNatura, Random random, int depth, float layerLuck, float variantLuck
    ) {
        return isNatura
                ? OreRegistry.rollNaturaLayerOre(random, depth, layerLuck, variantLuck)
                : OreRegistry.rollLayerOre(random, depth, layerLuck, variantLuck);
    }

    private static void recordExcavation(ServerWorld world, BlockPos pos, int count) {
        if (world.getRegistryKey().equals(ItemTeleport.NATURA_KEY)) {
            NaturaSpawnGenerator.NaturaWorldState ns = NaturaSpawnGenerator.getState(world);
            ns.recordExcavated(pos, count);
            if (ns.mineExcavated >= NaturaSpawnGenerator.DEFAULT_MINE_CAPACITY) {
                NaturaSpawnGenerator.resetMine(world);
            }
        } else {
            LunaSpawnGenerator.LunaWorldState ls = LunaSpawnGenerator.getState(world);
            ls.recordExcavated(world, pos, count);
            if (ls.mineExcavated >= LunaSpawnGenerator.DEFAULT_MINE_CAPACITY) {
                LunaSpawnGenerator.resetMine(world);
            }
        }
    }

    private static final long[] MILESTONES = {100L, 500L, 1_000L, 5_000L, 10_000L, 25_000L, 50_000L, 100_000L};

    private static void checkMiningMilestones(ServerWorld world, ServerPlayerEntity player, long before, long after) {
        if (after <= before) return;
        MiningMastery rankBefore = MiningMastery.forBlocks(before);
        MiningMastery rankAfter = MiningMastery.forBlocks(after);
        if (rankAfter.ordinal() > rankBefore.ordinal()) {
            world.getServer().getPlayerManager().broadcast(
                    net.minecraft.text.Text.literal("§6★ [MASTERY RANK UP] §f" + player.getName().getString()
                            + " §eascended to " + rankAfter.colorCode + rankAfter.title
                            + " §7(" + rankAfter.formattedBonusSummary() + ")!"),
                    false
            );
            world.playSound(null, player.getBlockPos(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 1.15f);
        }
        for (long m : MILESTONES) {
            if (before < m && after >= m) {
                world.getServer().getPlayerManager().broadcast(
                        net.minecraft.text.Text.literal("§6🏆 [MILESTONE] §f" + player.getName().getString()
                                + " §ereached §b" + String.format("%,d", m) + " §eblocks mined!"),
                        false
                );
                world.playSound(null, player.getBlockPos(),
                        SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.9f, 1.2f);
            }
        }
    }

    private static List<BlockPos> collectAoETargets(int explosionType, BlockPos center, Direction facing) {
        List<BlockPos> targets = new ArrayList<>();
        switch (explosionType) {
            case 1 -> {
                for (int x = -1; x <= 1; x++) {
                    for (int y = -1; y <= 1; y++) {
                        for (int z = -1; z <= 1; z++) {
                            if (x == 0 && y == 0 && z == 0) continue;
                            targets.add(center.add(x, y, z));
                        }
                    }
                }
            }
            case 2 -> {
                for (int[] dir : EIGHT_DIRECTIONS) {
                    for (int dist = 1; dist <= 5; dist++) {
                        targets.add(new BlockPos(
                                center.getX() + dir[0] * dist,
                                center.getY(),
                                center.getZ() + dir[2] * dist
                        ));
                    }
                }
            }
            case 3 -> {
                for (int x = -1; x <= 1; x++) {
                    for (int z = -1; z <= 1; z++) {
                        for (int y = 0; y >= -13; y--) {
                            if (x == 0 && y == 0 && z == 0) continue;
                            targets.add(center.add(x, y, z));
                        }
                    }
                }
            }
            case 4 -> addSphere(targets, center, 4);
            case 5 -> {
                for (int d = -2; d <= 2; d++) {
                    if (d == 0) continue;
                    targets.add(center.add(d, 0, 0));
                    targets.add(center.add(0, 0, d));
                    targets.add(center.add(0, d, 0));
                }
            }
            case 6 -> {
                for (int x = -3; x <= 3; x++) {
                    for (int z = -3; z <= 3; z++) {
                        if (x * x + z * z > 10) continue;
                        for (int y = -1; y <= 1; y++) {
                            if (x == 0 && y == 0 && z == 0) continue;
                            targets.add(center.add(x, y, z));
                        }
                    }
                }
            }
            case 7 -> addSphere(targets, center, 5);
            case 8 -> {
                // 3x1 Horizontal Slice (Verdant Pick)
                Direction left = facing.rotateYCounterclockwise();
                Direction right = facing.rotateYClockwise();
                targets.add(center.offset(left));
                targets.add(center.offset(right));
                targets.add(center.offset(facing));
                targets.add(center.offset(facing).offset(left));
                targets.add(center.offset(facing).offset(right));
            }
            case 9 -> {
                // 5-Block Forward Drill (Basalt Crusher)
                for (int d = 1; d <= 5; d++) {
                    BlockPos step = center.offset(facing, d);
                    targets.add(step);
                    targets.add(step.down());
                }
            }
            case 10 -> {
                // Diamond Burst r=3 (Jade Excavator — Manhattan distance <= 3)
                for (int x = -3; x <= 3; x++) {
                    for (int y = -3; y <= 3; y++) {
                        for (int z = -3; z <= 3; z++) {
                            if (x == 0 && y == 0 && z == 0) continue;
                            if (Math.abs(x) + Math.abs(y) + Math.abs(z) <= 3) {
                                targets.add(center.add(x, y, z));
                            }
                        }
                    }
                }
            }
            case 11 -> {
                // Twin X-Cross Cleave (Obsidian Reaver — 3D diagonal arms)
                for (int d = -3; d <= 3; d++) {
                    if (d == 0) continue;
                    targets.add(center.add(d, 0, d));
                    targets.add(center.add(d, 0, -d));
                    targets.add(center.add(d, d, 0));
                    targets.add(center.add(d, -d, 0));
                    targets.add(center.add(0, d, d));
                    targets.add(center.add(0, d, -d));
                }
            }
            case 12 -> addSphere(targets, center, 6); // Gaia Worldbreaker (r=6)
            case 13 -> addSphere(targets, center, 7); // Zenith Annihilator (r=7)
            default -> {
            }
        }
        return targets;
    }

    private static void addSphere(List<BlockPos> targets, BlockPos center, int r) {
        int rSq = r * r;
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    if (x * x + y * y + z * z <= rSq) {
                        targets.add(center.add(x, y, z));
                    }
                }
            }
        }
    }

    private static void executeBatchAoE(
            ServerWorld world,
            ServerPlayerEntity player,
            OreInventoryState inventory,
            List<BlockPos> targets,
            BlockPos center,
            float layerLuck,
            float variantLuckMult,
            Set<BlockPos> minedPositions
    ) {
        Random random = world.getRandom();
        UUID playerId = player.getUuid();
        BlockPos feet = player.getBlockPos();
        BlockPos head = feet.up();
        int brokenCount = 0;

        int minY = getMinMineY(world);
        for (BlockPos target : targets) {
            if (target.getY() > SURFACE_Y || target.getY() < minY) continue;
            if (target.equals(feet) || target.equals(head)) continue;

            BlockState state = world.getBlockState(target);
            if (state.isAir()) continue;

            if (state.isOf(ModBlocks.UNREVEALED_ROCK)) {
                int depth = MineLayer.depthFromY(target.getY());
                boolean isNatura = world.getRegistryKey().equals(ItemTeleport.NATURA_KEY);
                OreRegistry.RolledOre rolled = rollForDimension(isNatura, random, depth, layerLuck, variantLuckMult);
                if (rolled.ore().isProtected()) {
                    world.setBlockState(target, rolled.ore().block().withVariant(rolled.variant()), Block.NOTIFY_LISTENERS);
                    triggerTierSpawnEffects(world, player, rolled.ore(), target);
                    continue;
                }
                world.setBlockState(target, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                inventory.addOre(playerId, rolled.ore().id(), rolled.variant(), 1);
                minedPositions.add(target.toImmutable());
                brokenCount++;
            } else {
                OreRegistry.OreDefinition ore = OreRegistry.getByBlock(state.getBlock());
                if (ore == null) continue;
                if (ore.isProtected()) {
                    continue;
                }
                OreVariant variant = RngOreBlock.getVariant(state);
                world.setBlockState(target, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                inventory.addOre(playerId, ore.id(), variant, 1);
                minedPositions.add(target.toImmutable());
                brokenCount++;
            }
        }

        if (brokenCount > 0) {
            world.playSound(null, center, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.45f, 1.3f);
            world.spawnParticles(ParticleTypes.EXPLOSION,
                    center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5,
                    3, 0.5, 0.5, 0.5, 0.0);
        }
    }

    /**
     * Detonates a Cluster Bomb sphere at {@code center}, collecting normal ores,
     * keeping Exotic+ ores 100% protected, and revealing all newly exposed neighbors.
     */
    public static int detonateClusterBomb(ServerWorld world, ServerPlayerEntity player, BlockPos center, int radius) {
        float bestLayerLuck = 1.5f;
        for (int i = 0; i < 9; i++) {
            ItemStack s = player.getInventory().getStack(i);
            if (s.getItem() instanceof LunaPickaxe pick) {
                bestLayerLuck = Math.max(bestLayerLuck, pick.layerLuck);
            }
        }
        ServerEventManager.ServerEventType activeEvent = ServerEventManager.getActiveEvent();
        float effectiveLayerLuck = bestLayerLuck * activeEvent.getLayerLuckMult()
                * LunaPlayerQoL.getLuckMultiplier(player.getUuid())
                * LunaPlayerQoL.getGearLayerLuckBonus(player);
        float effectiveVariantLuck = activeEvent.getVariantLuckMult()
                * LunaPlayerQoL.getGearVariantLuckBonus(player);

        OreInventoryState inventory = OreInventoryState.get(world.getServer());
        long minedBefore = inventory.getBlocksMined(player.getUuid());
        List<BlockPos> targets = new ArrayList<>();
        targets.add(center);
        addSphere(targets, center, radius);

        Set<BlockPos> minedPositions = new HashSet<>();
        executeBatchAoE(world, player, inventory, targets, center, effectiveLayerLuck, effectiveVariantLuck, minedPositions);

        if (minedPositions.isEmpty()) return 0;

        Random random = world.getRandom();
        int minY = getMinMineY(world);
        Set<BlockPos> toReveal = new HashSet<>();
        for (BlockPos mined : minedPositions) {
            for (Direction dir : DIRECTIONS) {
                BlockPos neighbor = mined.offset(dir);
                if (neighbor.getY() > SURFACE_Y || neighbor.getY() < minY) continue;
                if (world.getBlockState(neighbor).isOf(ModBlocks.UNREVEALED_ROCK)) {
                    toReveal.add(neighbor.toImmutable());
                }
            }
        }
        boolean isNatura = world.getRegistryKey().equals(ItemTeleport.NATURA_KEY);
        for (BlockPos revealPos : toReveal) {
            int depth = MineLayer.depthFromY(revealPos.getY());
            OreRegistry.RolledOre rolled = rollForDimension(isNatura, random, depth, effectiveLayerLuck, effectiveVariantLuck);
            world.setBlockState(revealPos, rolled.ore().block().withVariant(rolled.variant()), Block.NOTIFY_LISTENERS);
            if (rolled.ore().tier().hasSpawnAnnouncement()) {
                triggerTierSpawnEffects(world, player, rolled.ore(), revealPos);
            }
        }

        recordExcavation(world, center, minedPositions.size());
        checkMiningMilestones(world, player, minedBefore, inventory.getBlocksMined(player.getUuid()));
        ModNetworking.syncPlayerOres(player);
        return minedPositions.size();
    }

    /**
     * Authentic REx Exotic+ Tier-ONLY spawn effects, escalating sounds, and 10-second Top-Center Spawn Message.
     * - Triggered strictly by OreTier (Exotic and above), NEVER by Ionized/Spectral variants.
     * - Displays ONLY the mysterious bold-italic spawn message (never the ore name or coordinates!).
     */
    public static void triggerTierSpawnEffects(
            ServerWorld world,
            ServerPlayerEntity player,
            OreRegistry.OreDefinition ore,
            BlockPos pos
    ) {
        OreTier tier = ore.tier();
        if (!tier.hasSpawnAnnouncement()) return;

        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;

        // Escalating tier-specific WOW spawn particles & authentic REx: Reincarnated tier spawn sounds
        switch (tier) {
            case EXOTIC -> {
                world.spawnParticles(ParticleTypes.END_ROD, cx, cy, cz, 16, 0.7, 0.7, 0.7, 0.04);
                world.spawnParticles(ParticleTypes.SNOWFLAKE, cx, cy, cz, 14, 0.8, 0.8, 0.8, 0.02);
                world.playSound(null, player.getBlockPos(), ModSounds.SPAWN_EXOTIC, SoundCategory.PLAYERS, 1.0f, 1.0f);
            }
            case EXQUISITE -> {
                world.spawnParticles(ParticleTypes.END_ROD, cx, cy, cz, 26, 0.9, 0.9, 0.9, 0.06);
                world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 20, 0.7, 0.7, 0.7, 0.04);
                world.playSound(null, player.getBlockPos(), ModSounds.SPAWN_EXQUISITE, SoundCategory.PLAYERS, 1.0f, 1.0f);
            }
            case TRANSCENDENT -> {
                world.spawnParticles(ParticleTypes.END_ROD, cx, cy + 1.2, cz, 36, 0.35, 1.8, 0.35, 0.07);
                world.spawnParticles(ParticleTypes.FIREWORK, cx, cy, cz, 24, 0.7, 1.0, 0.7, 0.12);
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, cx, cy, cz, 24, 0.9, 0.9, 0.9, 0.12);
                world.playSound(null, player.getBlockPos(), ModSounds.SPAWN_TRANSCENDENT, SoundCategory.PLAYERS, 1.0f, 1.0f);
            }
            case ENIGMATIC -> {
                world.spawnParticles(ParticleTypes.DRAGON_BREATH, cx, cy, cz, 45, 1.1, 1.1, 1.1, 0.06);
                world.spawnParticles(ParticleTypes.FIREWORK, cx, cy, cz, 35, 0.8, 1.4, 0.8, 0.15);
                world.spawnParticles(ParticleTypes.END_ROD, cx, cy + 1.5, cz, 40, 0.4, 2.2, 0.4, 0.08);
                world.playSound(null, player.getBlockPos(), ModSounds.SPAWN_ENIGMATIC, SoundCategory.PLAYERS, 1.0f, 1.0f);
            }
            case UNFATHOMABLE -> {
                world.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, cx, cy, cz, 65, 1.3, 1.3, 1.3, 0.25);
                world.spawnParticles(ParticleTypes.FIREWORK, cx, cy, cz, 45, 1.0, 1.6, 1.0, 0.16);
                world.spawnParticles(ParticleTypes.END_ROD, cx, cy + 1.8, cz, 50, 0.45, 2.5, 0.45, 0.09);
                world.playSound(null, player.getBlockPos(), ModSounds.SPAWN_UNFATHOMABLE, SoundCategory.PLAYERS, 1.0f, 1.0f);
            }
            case OTHERWORLDLY -> {
                world.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, cx, cy, cz, 75, 1.4, 1.4, 1.4, 0.3);
                world.spawnParticles(ParticleTypes.DRAGON_BREATH, cx, cy, cz, 55, 1.3, 1.3, 1.3, 0.07);
                world.spawnParticles(ParticleTypes.END_ROD, cx, cy + 2.0, cz, 55, 0.45, 2.8, 0.45, 0.1);
                world.playSound(null, player.getBlockPos(), ModSounds.SPAWN_OTHERWORLDLY, SoundCategory.PLAYERS, 1.0f, 1.0f);
            }
            case IMAGINARY -> {
                world.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, cx, cy, cz, 85, 1.5, 1.5, 1.5, 0.32);
                world.spawnParticles(ParticleTypes.FIREWORK, cx, cy, cz, 60, 1.2, 2.0, 1.2, 0.2);
                world.spawnParticles(ParticleTypes.END_ROD, cx, cy + 2.2, cz, 65, 0.5, 3.0, 0.5, 0.12);
                world.playSound(null, player.getBlockPos(), ModSounds.SPAWN_IMAGINARY, SoundCategory.PLAYERS, 1.0f, 1.0f);
            }
            default -> {
                // Zenith: cataclysmic cosmic spectacle!
                world.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, cx, cy, cz, 95, 1.6, 1.6, 1.6, 0.35);
                world.spawnParticles(ParticleTypes.FIREWORK, cx, cy, cz, 70, 1.3, 2.2, 1.3, 0.22);
                world.spawnParticles(ParticleTypes.DRAGON_BREATH, cx, cy, cz, 65, 1.4, 1.4, 1.4, 0.08);
                world.spawnParticles(ParticleTypes.END_ROD, cx, cy + 2.5, cz, 75, 0.55, 3.2, 0.55, 0.14);
                world.playSound(null, player.getBlockPos(), ModSounds.SPAWN_ZENITH, SoundCategory.PLAYERS, 1.0f, 1.0f);
            }
        }

        // Broadcast ONLY the mysterious spawn message (no ore name, no coordinates!) for 10 seconds (200 ticks)
        // Priority = tier.ordinal() so rarer tiers are never overwritten by lower-tier spawns!
        String spawnMessage = ore.resolveSpawnMessage();
        if (spawnMessage != null && !spawnMessage.isEmpty()) {
            ModNetworking.broadcastSpawnBanner(
                    world.getServer(),
                    spawnMessage,
                    "",
                    tier.getColor(),
                    200,
                    tier.ordinal()
            );
        }
    }
}