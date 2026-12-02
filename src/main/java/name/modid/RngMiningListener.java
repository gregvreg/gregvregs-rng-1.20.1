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
        // Up to +15% Layer Luck at 50x streak
        return 1.0f + (streak * 0.003f);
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

            // Pickaxe AoE passive proc (boosted by Offhand Overclock Core! Supports 2-3 abilities on T8-T13!)
            float effectiveProc = pickaxe.procRate * LunaPlayerQoL.getGearProcRateBonus(serverPlayer);
            Direction hFacing = serverPlayer.getHorizontalFacing();
            List<BlockPos> combinedTargets = new ArrayList<>();
            if (pickaxe.explosionType > 0 && random.nextFloat() < effectiveProc) {
                combinedTargets.addAll(collectAoETargets(pickaxe.explosionType, pos, hFacing));
            }
            for (int extraType : pickaxe.extraExplosionTypes) {
                if (extraType > 0 && random.nextFloat() < (effectiveProc * 0.65f)) {
                    combinedTargets.addAll(collectAoETargets(extraType, pos, hFacing));
                }
            }
            if (!combinedTargets.isEmpty()) {
                executeBatchAoE(
                        serverWorld, serverPlayer, inventory, combinedTargets, pos,
                        effectiveLayerLuck, effectiveVariantLuck, minedPositions
                );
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
        Direction left = facing.rotateYCounterclockwise();
        Direction right = facing.rotateYClockwise();
        switch (explosionType) {
            case 1 -> {
                // T4 Nostalgic Axe: Sideways Twin Cones (blasting left & right cones!)
                for (int side : new int[]{-1, 1}) {
                    Direction dir = side < 0 ? left : right;
                    for (int dist = 1; dist <= 4; dist++) {
                        int r = Math.min(2, dist / 2);
                        BlockPos base = center.offset(dir, dist);
                        for (int dy = -r; dy <= r; dy++) {
                            for (int df = -r; df <= r; df++) {
                                if (dy * dy + df * df <= r * r + 1) {
                                    targets.add(base.offset(facing, df).up(dy));
                                }
                            }
                        }
                    }
                }
            }
            case 2 -> {
                // T6 Nilaxe: 8-Way Horizontal Energy Rays (6 blocks outward)
                for (int[] dir : EIGHT_DIRECTIONS) {
                    for (int dist = 1; dist <= 6; dist++) {
                        targets.add(new BlockPos(
                                center.getX() + dir[0] * dist,
                                center.getY(),
                                center.getZ() + dir[2] * dist
                        ));
                    }
                }
            }
            case 3 -> {
                // T9 Marble Sovereign: Twin Vertical Pillars (Up +6 & Down -10)
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        for (int dy = -10; dy <= 6; dy++) {
                            if (dx == 0 && dy == 0 && dz == 0) continue;
                            if (Math.abs(dx) + Math.abs(dz) <= 1 || dy % 2 == 0) {
                                targets.add(center.add(dx, dy, dz));
                            }
                        }
                    }
                }
            }
            case 4 -> {
                // T10 Celestial Striker: Sky-Burst Orbs (5 mini-spheres firing UP + 4 horizontal sides!)
                addSphere(targets, center.up(4), 2);
                addSphere(targets, center.north(4), 2);
                addSphere(targets, center.south(4), 2);
                addSphere(targets, center.east(4), 2);
                addSphere(targets, center.west(4), 2);
                // Connecting energy trails
                for (int d = 1; d <= 3; d++) {
                    targets.add(center.up(d));
                    targets.add(center.north(d));
                    targets.add(center.south(d));
                    targets.add(center.east(d));
                    targets.add(center.west(d));
                }
            }
            case 5 -> {
                // T2 Lunar Carver: Crescent Moon Arc (curved sweep in front of player)
                for (int i = -3; i <= 3; i++) {
                    int fwd = 2 - (i * i) / 4;
                    BlockPos p = center.offset(facing, fwd).offset(right, i);
                    if (!p.equals(center)) targets.add(p);
                    if (Math.abs(i) <= 2) {
                        targets.add(p.up());
                    }
                }
            }
            case 6 -> {
                // T8 Frostbite Maul: Hollow Ice Ring Nova (r=4 shockwave ring!)
                for (int x = -4; x <= 4; x++) {
                    for (int z = -4; z <= 4; z++) {
                        int dSq = x * x + z * z;
                        if (dSq >= 6 && dSq <= 17) {
                            for (int y = -1; y <= 1; y++) {
                                targets.add(center.add(x, y, z));
                            }
                        }
                    }
                }
            }
            case 7 -> {
                // T11 Singularity Breaker: Double Spiral Vortex (twin twisting helices!)
                for (int step = 1; step <= 14; step++) {
                    double angle1 = step * 0.65;
                    double angle2 = angle1 + Math.PI;
                    double rad = 1.4 + step * 0.16;
                    int y = -(step / 2) + 2;
                    for (double ang : new double[]{angle1, angle2}) {
                        int ox = (int) Math.round(Math.cos(ang) * rad);
                        int oz = (int) Math.round(Math.sin(ang) * rad);
                        BlockPos bp = center.add(ox, y, oz);
                        targets.add(bp);
                        targets.add(bp.up());
                    }
                }
                addSphere(targets, center, 2);
            }
            case 8 -> {
                // T1 Verdant Pick: 3x1 Horizontal Slice
                targets.add(center.offset(left));
                targets.add(center.offset(right));
                targets.add(center.offset(facing));
                targets.add(center.offset(facing).offset(left));
                targets.add(center.offset(facing).offset(right));
            }
            case 9 -> {
                // T3 Basalt Crusher: Forward Cone Blast (widens forward along player look!)
                for (int dist = 1; dist <= 4; dist++) {
                    int r = (dist <= 1) ? 0 : (dist <= 3 ? 1 : 2);
                    BlockPos base = center.offset(facing, dist);
                    for (int side = -r; side <= r; side++) {
                        for (int dy = -r; dy <= r; dy++) {
                            if (side * side + dy * dy <= r * r + 1) {
                                targets.add(base.offset(right, side).up(dy));
                            }
                        }
                    }
                }
            }
            case 10 -> {
                // T5 Jade Excavator: Diamond Octahedron (Manhattan r=3)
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
                // T7 Obsidian Reaver: Twin 3D X-Cross Cleave
                for (int d = -4; d <= 4; d++) {
                    if (d == 0) continue;
                    targets.add(center.add(d, 0, d));
                    targets.add(center.add(d, 0, -d));
                    targets.add(center.add(d, d, 0));
                    targets.add(center.add(d, -d, 0));
                    targets.add(center.add(0, d, d));
                    targets.add(center.add(0, d, -d));
                }
            }
            case 12 -> {
                // T12 Gaia Worldbreaker: Branching World Roots (5 winding root tendrils!)
                for (int root = 0; root < 5; root++) {
                    double baseAng = root * (Math.PI * 2.0 / 5.0);
                    for (int step = 1; step <= 8; step++) {
                        double ang = baseAng + Math.sin(step * 0.7) * 0.35;
                        int ox = (int) Math.round(Math.cos(ang) * step);
                        int oz = (int) Math.round(Math.sin(ang) * step);
                        int oy = (step % 3 == 0 ? -1 : 0) - (step / 4);
                        BlockPos bp = center.add(ox, oy, oz);
                        targets.add(bp);
                        targets.add(bp.up());
                        targets.add(bp.down());
                    }
                }
                addSphere(targets, center, 2);
            }
            case 13 -> {
                // T13 Zenith Annihilator: Cosmic Starburst Orbs (Center + 6 Floating Spheres: Up, Down, N, S, E, W!)
                addSphere(targets, center, 2);
                addSphere(targets, center.up(5), 2);
                addSphere(targets, center.down(5), 2);
                addSphere(targets, center.north(5), 2);
                addSphere(targets, center.south(5), 2);
                addSphere(targets, center.east(5), 2);
                addSphere(targets, center.west(5), 2);
                for (int d = 1; d <= 4; d++) {
                    targets.add(center.up(d));
                    targets.add(center.down(d));
                    targets.add(center.north(d));
                    targets.add(center.south(d));
                    targets.add(center.east(d));
                    targets.add(center.west(d));
                }
            }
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
            if (s.getItem() instanceof LunaPickaxe pick && pick.tier < 99) {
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

        // Custom RGB ore-colored shockwave ring burst on Exotic+ spawn!
        org.joml.Vector3f oreRgb = RngOreBlock.rgbToVec3(ore.hudColor() & 0xFFFFFF);
        org.joml.Vector3f brightRgb = new org.joml.Vector3f(
                Math.min(1.0f, oreRgb.x + 0.35f),
                Math.min(1.0f, oreRgb.y + 0.35f),
                Math.min(1.0f, oreRgb.z + 0.35f)
        );
        int ringPts = tier.ordinal() >= OreTier.UNFATHOMABLE.ordinal() ? 36 : 20;
        double ringRad = tier.ordinal() >= OreTier.UNFATHOMABLE.ordinal() ? 2.6 : 1.5;
        for (int i = 0; i < ringPts; i++) {
            double ang = (Math.PI * 2.0 * i) / ringPts;
            world.spawnParticles(
                    new net.minecraft.particle.DustColorTransitionParticleEffect(oreRgb, brightRgb, 2.0f),
                    cx + Math.cos(ang) * ringRad, cy + 0.2, cz + Math.sin(ang) * ringRad,
                    1, 0.05, 0.15, 0.05, 0.02
            );
        }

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