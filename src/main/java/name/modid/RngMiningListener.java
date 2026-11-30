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
import net.minecraft.text.Text;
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
 * - Multi-layer On-Exposure generation with transition zones
 * - Ionized & Spectral variant rolling + in-world persistence
 * - 4 Batch AoE pickaxe abilities (Cube, 8-Way Rays, Light Pillar, Void Sphere)
 * - Protected Ores + Disguised Chills
 * - Dynamic Caves (Normal, Frozen, Geode, Prismatic, Gilded)
 * - Server Event multipliers & Mine Capacity auto-reset
 */
public class RngMiningListener {

    public static final int SURFACE_Y = 62;
    public static final int MIN_MINE_Y = -63;
    private static final float BASE_CAVE_CHANCE = 1.0f / 65.0f;
    private static final Direction[] DIRECTIONS = Direction.values();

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
                announceVariantCollected(serverWorld, serverPlayer, brokenOre, brokenVariant);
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

            // Reveal each newly exposed block using depth-based layers + Layer Luck
            for (BlockPos revealPos : toReveal) {
                int depth = MineLayer.depthFromY(revealPos.getY());
                OreRegistry.RolledOre rolled = OreRegistry.rollLayerOre(
                        random, depth, effectiveLayerLuck, effectiveVariantLuck);
                serverWorld.setBlockState(
                        revealPos,
                        rolled.ore().block().withVariant(rolled.variant()),
                        Block.NOTIFY_LISTENERS
                );
                if (rolled.ore().isProtected() || rolled.variant() == OreVariant.SPECTRAL) {
                    announceDiscovery(serverWorld, serverPlayer, rolled, revealPos);
                }
            }

            // Cave generation roll (only when mining below surface crust)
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

            // Record mine capacity progress & trigger automatic Mine Reset if full
            LunaSpawnGenerator.LunaWorldState lunaState = LunaSpawnGenerator.getState(serverWorld);
            lunaState.recordExcavated(serverWorld, pos, minedPositions.size());
            if (lunaState.mineExcavated >= LunaSpawnGenerator.DEFAULT_MINE_CAPACITY) {
                LunaSpawnGenerator.resetMine(serverWorld);
            }

            // Sync updated virtual ore inventory once per break event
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
                // Nilaxe: 8 horizontal energy rays of length 5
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
                // Singularity Breaker: Void Implosion Sphere (radius 4)
                int r = 4;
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
            default -> {
            }
        }
        return targets;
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
                    // Protected ore: reveal intact instead of destroying in the blast
                    world.setBlockState(target, rolled.ore().block().withVariant(rolled.variant()), Block.NOTIFY_LISTENERS);
                    announceDiscovery(world, player, rolled, target);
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
            world.playSound(
                    null,
                    center,
                    SoundEvents.ENTITY_GENERIC_EXPLODE,
                    SoundCategory.PLAYERS,
                    0.45f,
                    1.3f
            );
            world.spawnParticles(
                    ParticleTypes.EXPLOSION,
                    center.getX() + 0.5,
                    center.getY() + 0.5,
                    center.getZ() + 0.5,
                    3, 0.5, 0.5, 0.5, 0.0
            );
        }
    }

    public static void announceDiscovery(
            ServerWorld world,
            ServerPlayerEntity player,
            OreRegistry.RolledOre rolled,
            BlockPos pos
    ) {
        OreRegistry.OreDefinition ore = rolled.ore();
        OreVariant variant = rolled.variant();

        // Luna Refuge Disguised Chill atmosphere for Exotic+ discoveries
        if (ore.isProtected()) {
            player.sendMessage(Text.literal("§b§oA chill goes down your spine..."), false);
        }

        String variantPrefix = variant == OreVariant.NORMAL
                ? ""
                : "§" + variant.getFormatting().getCode() + (variant == OreVariant.IONIZED ? "⚡ IONIZED " : "🌌 SPECTRAL ");
        String tierColor = "§" + ore.tier().getChatFormatting().getCode();

        Text msg = Text.literal(
                "§d✦ " + variantPrefix + tierColor + ore.displayName().toUpperCase()
                        + " §d✦ §f[" + ore.tier().getDisplayName() + "] §7("
                        + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")"
        );

        // Broadcast Exquisite+ globally; Exotic locally to the discoverer
        if (ore.tier().ordinal() >= OreTier.EXQUISITE.ordinal() || variant == OreVariant.SPECTRAL) {
            world.getServer().getPlayerManager().broadcast(
                    Text.literal("§6[GLOBAL] §e" + player.getName().getString() + " §ffound ").append(msg),
                    false
            );
        } else {
            player.sendMessage(msg, false);
        }

        world.playSound(
                null,
                player.getBlockPos(),
                SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                SoundCategory.PLAYERS,
                1.0f,
                variant == OreVariant.SPECTRAL ? 1.6f : 0.55f
        );
    }

    private static void announceVariantCollected(
            ServerWorld world,
            ServerPlayerEntity player,
            OreRegistry.OreDefinition ore,
            OreVariant variant
    ) {
        String icon = variant == OreVariant.IONIZED ? "§b⚡ IONIZED " : "§d🌌 SPECTRAL ";
        player.sendMessage(Text.literal(icon + "§fCollected " + ore.displayName() + "!"), true);
        world.playSound(null, player.getBlockPos(),
                SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.8f,
                variant == OreVariant.SPECTRAL ? 1.5f : 1.15f);
    }
}