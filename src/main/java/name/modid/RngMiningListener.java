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

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Core REx mining engine:
 * - 573m multi-layer On-Exposure generation with 20m transition zones
 * - Ionized & Spectral variant rolling + in-world persistence
 * - 7 Batch AoE pickaxe abilities (Cross Slash, Cube, 8-Way Rays, Ice Ring, Light Pillar, Void Sphere, Supernova)
 * - Escalating tier-scaled WOW spawn effects & sounds + 10-second Top-Center Spawn Banner
 * - Protected Ores + Disguised Chills
 * - Dynamic Caves & automatic Mine Reset
 */
public class RngMiningListener {

    public static final int SURFACE_Y = 62;
    public static final int MIN_MINE_Y = -511;
    private static final float BASE_CAVE_CHANCE = 1.0f / 65.0f;
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final NumberFormat NUM_FMT = NumberFormat.getIntegerInstance(Locale.US);

    private static final int[][] EIGHT_DIRECTIONS = {
            {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1},
            {1, 0, 1}, {1, 0, -1}, {-1, 0, 1}, {-1, 0, -1}
    };

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (world.isClient()) return;
            if (!world.getRegistryKey().equals(ItemTeleport.LUNA_REFUGE_KEY)) return;

            ServerWorld serverWorld = (ServerWorld) world;
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;

            ItemStack tool = serverPlayer.getMainHandStack();
            if (!(tool.getItem() instanceof LunaPickaxe pickaxe)) return;

            Block brokenBlock = state.getBlock();
            boolean wasUnrevealed = state.isOf(ModBlocks.UNREVEALED_ROCK);
            OreRegistry.OreDefinition brokenOre = wasUnrevealed ? null : OreRegistry.getByBlock(brokenBlock);
            if (!wasUnrevealed && brokenOre == null) return;

            Random random = serverWorld.getRandom();
            ServerEventManager.ServerEventType activeEvent = ServerEventManager.getActiveEvent();
            float effectiveLayerLuck = pickaxe.layerLuck * activeEvent.getLayerLuckMult();
            float effectiveVariantLuck = activeEvent.getVariantLuckMult();

            OreInventoryState inventory = OreInventoryState.get(serverWorld.getServer());
            UUID playerId = serverPlayer.getUuid();

            OreVariant brokenVariant;
            if (wasUnrevealed) {
                OreRegistry.RolledOre rolled = OreRegistry.rollLayerOre(
                        random, MineLayer.depthFromY(pos.getY()), effectiveLayerLuck, effectiveVariantLuck);
                brokenOre = rolled.ore();
                brokenVariant = rolled.variant();
            } else {
                brokenVariant = RngOreBlock.getVariant(state);
            }

            inventory.addOre(playerId, brokenOre.id(), brokenVariant, 1);
            if (brokenVariant != OreVariant.NORMAL) {
                playVariantCollectSound(serverWorld, serverPlayer, brokenVariant);
            }

            Set<BlockPos> minedPositions = new HashSet<>();
            minedPositions.add(pos.toImmutable());

            // Pickaxe AoE passive proc
            if (pickaxe.explosionType > 0 && random.nextFloat() < pickaxe.procRate) {
                List<BlockPos> targets = collectAoETargets(pickaxe.explosionType, pos);
                if (!targets.isEmpty()) {
                    executeBatchAoE(
                            serverWorld, serverPlayer, inventory, targets, pos,
                            effectiveLayerLuck, effectiveVariantLuck, minedPositions
                    );
                }
            }

            // On-Exposure: collect unique unrevealed neighbors around all mined blocks
            Set<BlockPos> toReveal = new HashSet<>();
            for (BlockPos mined : minedPositions) {
                for (Direction dir : DIRECTIONS) {
                    BlockPos neighbor = mined.offset(dir);
                    if (neighbor.getY() > SURFACE_Y || neighbor.getY() < MIN_MINE_Y) continue;
                    if (serverWorld.getBlockState(neighbor).isOf(ModBlocks.UNREVEALED_ROCK)) {
                        toReveal.add(neighbor.toImmutable());
                    }
                }
            }

            // Reveal each newly exposed block
            for (BlockPos revealPos : toReveal) {
                int depth = MineLayer.depthFromY(revealPos.getY());
                OreRegistry.RolledOre rolled = OreRegistry.rollLayerOre(
                        random, depth, effectiveLayerLuck, effectiveVariantLuck);
                serverWorld.setBlockState(
                        revealPos,
                        rolled.ore().block().withVariant(rolled.variant()),
                        Block.NOTIFY_LISTENERS
                );
                if (rolled.ore().tier().ordinal() >= OreTier.MASTER.ordinal() || rolled.variant() != OreVariant.NORMAL) {
                    triggerSpawnEffectsAndBanner(serverWorld, serverPlayer, rolled, revealPos);
                }
            }

            // Cave generation roll
            if (pos.getY() <= SURFACE_Y - 3) {
                float caveChance = BASE_CAVE_CHANCE * activeEvent.getCaveSpawnMult();
                if (random.nextFloat() < caveChance) {
                    float effectiveCaveTypeLuck = pickaxe.caveTypeLuck * activeEvent.getCaveTypeMult();
                    CaveType caveType = CaveType.rollCaveType(random, effectiveCaveTypeLuck);
                    CaveGenerator.generateCave(
                            serverWorld, serverPlayer, pos, caveType,
                            pickaxe.caveOreLuck, effectiveVariantLuck
                    );
                }
            }

            // Mine Capacity tracking & automatic Mine Reset
            LunaSpawnGenerator.LunaWorldState lunaState = LunaSpawnGenerator.getState(serverWorld);
            lunaState.recordExcavated(serverWorld, pos, minedPositions.size());
            if (lunaState.mineExcavated >= LunaSpawnGenerator.DEFAULT_MINE_CAPACITY) {
                LunaSpawnGenerator.resetMine(serverWorld);
            }

            ModNetworking.syncPlayerOres(serverPlayer);
        });
    }

    private static List<BlockPos> collectAoETargets(int explosionType, BlockPos center) {
        List<BlockPos> targets = new ArrayList<>();
        switch (explosionType) {
            case 1 -> {
                // Nostalgic Axe: 3x3x3 cube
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
                // Nilaxe: 8 horizontal rays of length 5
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
                // Celestial Striker: Vertical Light Pillar (3x14x3 downward)
                for (int x = -1; x <= 1; x++) {
                    for (int z = -1; z <= 1; z++) {
                        for (int y = 0; y >= -13; y--) {
                            if (x == 0 && y == 0 && z == 0) continue;
                            targets.add(center.add(x, y, z));
                        }
                    }
                }
            }
            case 4 -> {
                // Singularity Breaker: Void Implosion Sphere (r=4)
                addSphere(targets, center, 4);
            }
            case 5 -> {
                // Lunar Carver: 3x3 Cross Slash
                for (int d = -2; d <= 2; d++) {
                    if (d == 0) continue;
                    targets.add(center.add(d, 0, 0));
                    targets.add(center.add(0, 0, d));
                    targets.add(center.add(0, d, 0));
                }
            }
            case 6 -> {
                // Frostbite Maul: Ice Ring Nova (r=3, height 3)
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
            case 7 -> {
                // Zenith Annihilator: Cosmic Supernova Sphere (r=5)
                addSphere(targets, center, 5);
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

        for (BlockPos target : targets) {
            if (target.getY() > SURFACE_Y || target.getY() < MIN_MINE_Y) continue;
            if (target.equals(feet) || target.equals(head)) continue;

            BlockState state = world.getBlockState(target);
            if (state.isAir()) continue;

            if (state.isOf(ModBlocks.UNREVEALED_ROCK)) {
                int depth = MineLayer.depthFromY(target.getY());
                OreRegistry.RolledOre rolled = OreRegistry.rollLayerOre(random, depth, layerLuck, variantLuckMult);
                if (rolled.ore().isProtected() || rolled.variant() == OreVariant.SPECTRAL) {
                    world.setBlockState(target, rolled.ore().block().withVariant(rolled.variant()), Block.NOTIFY_LISTENERS);
                    triggerSpawnEffectsAndBanner(world, player, rolled, target);
                    continue;
                }
                world.setBlockState(target, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                inventory.addOre(playerId, rolled.ore().id(), rolled.variant(), 1);
                minedPositions.add(target.toImmutable());
                brokenCount++;
            } else {
                OreRegistry.OreDefinition ore = OreRegistry.getByBlock(state.getBlock());
                if (ore == null) continue;
                OreVariant variant = RngOreBlock.getVariant(state);
                if (ore.isProtected() || variant == OreVariant.SPECTRAL) {
                    continue;
                }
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
     * Escalating tier-scaled WOW spawn effects, sounds, and 10-second Top-Center Spawn Banner!
     */
    public static void triggerSpawnEffectsAndBanner(
            ServerWorld world,
            ServerPlayerEntity player,
            OreRegistry.RolledOre rolled,
            BlockPos pos
    ) {
        OreRegistry.OreDefinition ore = rolled.ore();
        OreVariant variant = rolled.variant();
        int tierOrd = ore.tier().ordinal();

        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;

        // === 1. Tier-Scaled Spawn Particles & Sounds ===
        if (tierOrd >= OreTier.ENIGMATIC.ordinal()) {
            // Enigmatic / Unfathomable / Zenith: MASSIVE cosmic spectacle!
            world.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, cx, cy, cz, 50, 1.2, 1.2, 1.2, 0.25);
            world.spawnParticles(ParticleTypes.FIREWORK, cx, cy, cz, 35, 0.8, 1.5, 0.8, 0.15);
            world.spawnParticles(ParticleTypes.DRAGON_BREATH, cx, cy, cz, 40, 1.0, 1.0, 1.0, 0.05);
            world.spawnParticles(ParticleTypes.END_ROD, cx, cy + 1.5, cz, 30, 0.4, 2.0, 0.4, 0.08);
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.PLAYERS, 1.0f, 0.9f);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.8f, 1.1f);
            world.playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 1.2f);
        } else if (tierOrd >= OreTier.EXQUISITE.ordinal() || variant == OreVariant.SPECTRAL) {
            // Exquisite / Transcendent / Spectral: tall vertical light pillar + thunderous chord!
            world.spawnParticles(ParticleTypes.FIREWORK, cx, cy, cz, 24, 0.6, 1.2, 0.6, 0.12);
            world.spawnParticles(ParticleTypes.END_ROD, cx, cy + 1.0, cz, 25, 0.3, 1.6, 0.3, 0.06);
            world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 20, 0.7, 0.7, 0.7, 0.04);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.65f, 1.3f);
            world.playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.9f, 1.05f);
        } else if (tierOrd >= OreTier.EXOTIC.ordinal()) {
            // Exotic: beacon activation + expanding energy ring!
            world.spawnParticles(ParticleTypes.END_ROD, cx, cy, cz, 20, 0.8, 0.8, 0.8, 0.05);
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, cx, cy, cz, 18, 0.7, 0.7, 0.7, 0.1);
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.9f, 1.25f);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 0.55f);
        } else if (tierOrd >= OreTier.MYTHIC.ordinal()) {
            // Mythic: beacon pulse + enchant vortex
            world.spawnParticles(ParticleTypes.ENCHANT, cx, cy, cz, 22, 0.7, 0.7, 0.7, 0.4);
            world.spawnParticles(ParticleTypes.PORTAL, cx, cy, cz, 16, 0.6, 0.6, 0.6, 0.2);
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 0.85f, 1.3f);
        } else if (tierOrd >= OreTier.SURREAL.ordinal() || variant == OreVariant.IONIZED) {
            // Surreal / Ionized: crisp crystalline sparkle + chime
            world.spawnParticles(variant == OreVariant.IONIZED ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.END_ROD,
                    cx, cy, cz, 12, 0.5, 0.5, 0.5, 0.06);
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.9f, 1.15f);
        } else {
            // Master: light sparkle + soft chime (no banner spam)
            world.spawnParticles(ParticleTypes.END_ROD, cx, cy, cz, 6, 0.4, 0.4, 0.4, 0.03);
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.5f, 1.4f);
            return;
        }

        // === 2. Top-Center 10-Second Spawn Banner (200 ticks) ===
        String variantPrefix = variant == OreVariant.NORMAL
                ? ""
                : (variant == OreVariant.IONIZED ? "⚡ IONIZED " : "🌌 SPECTRAL ");
        int bannerColor = variant == OreVariant.SPECTRAL
                ? 0xFFFF55FF
                : (variant == OreVariant.IONIZED ? 0xFF55FFFF : ore.hudColor());

        String title = "✦ " + variantPrefix + ore.displayName().toUpperCase() + " ✦";
        String rarityText = "1/" + NUM_FMT.format((long) ore.baseRarity());
        String chill = ore.isProtected() ? "A chill goes down your spine...  •  " : "";
        String subtitle = chill + "[" + ore.tier().getDisplayName() + " • " + rarityText + "]  ("
                + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")";

        if (tierOrd >= OreTier.EXQUISITE.ordinal() || variant == OreVariant.SPECTRAL) {
            ModNetworking.broadcastSpawnBanner(
                    world.getServer(),
                    title,
                    player.getName().getString() + " found " + subtitle,
                    bannerColor,
                    200
            );
        } else {
            ModNetworking.sendSpawnBanner(player, title, subtitle, bannerColor, 200);
        }
    }

    private static void playVariantCollectSound(ServerWorld world, ServerPlayerEntity player, OreVariant variant) {
        world.playSound(null, player.getBlockPos(),
                SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.75f,
                variant == OreVariant.SPECTRAL ? 1.6f : 1.2f);
    }
}