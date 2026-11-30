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
 * Handles REx-style On-Exposure mining, batch AoE pickaxe procs, Protected Ores,
 * and persistent virtual ore crediting.
 */
public class RngMiningListener {

    public static final int SURFACE_Y = 62;
    private static final int MIN_MINE_Y = -63;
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
            float luckMultiplier = pickaxe.luckMultiplier;
            OreInventoryState inventory = OreInventoryState.get(serverWorld.getServer());
            UUID playerId = serverPlayer.getUuid();

            if (wasUnrevealed) {
                brokenOre = OreRegistry.rollLayerOre(random, luckMultiplier);
            }
            inventory.addOre(playerId, brokenOre.id(), 1);

            Set<BlockPos> minedPositions = new HashSet<>();
            minedPositions.add(pos.toImmutable());

            // Pickaxe AoE passive proc
            if (pickaxe.explosionType > 0 && random.nextFloat() < pickaxe.procRate) {
                List<BlockPos> targets = collectAoETargets(pickaxe.explosionType, pos);
                if (!targets.isEmpty()) {
                    executeBatchAoE(serverWorld, serverPlayer, inventory, targets, pos, luckMultiplier, minedPositions);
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

            // Reveal each exposed unrevealed_rock block using the player's Layer Luck
            for (BlockPos revealPos : toReveal) {
                OreRegistry.OreDefinition rolled = OreRegistry.rollLayerOre(random, luckMultiplier);
                serverWorld.setBlockState(revealPos, rolled.block().getDefaultState(), Block.NOTIFY_LISTENERS);
                if (rolled.isProtected()) {
                    announceProtectedOre(serverWorld, serverPlayer, rolled, revealPos);
                }
            }

            // Sync updated virtual ore inventory once per break event
            ModNetworking.syncPlayerOres(serverPlayer);
        });
    }

    private static List<BlockPos> collectAoETargets(int explosionType, BlockPos center) {
        List<BlockPos> targets = new ArrayList<>();
        if (explosionType == 1) {
            // Nostalgic Axe: 3x3x3 cube
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && y == 0 && z == 0) continue;
                        targets.add(center.add(x, y, z));
                    }
                }
            }
        } else if (explosionType == 2) {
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
        return targets;
    }

    private static void executeBatchAoE(
            ServerWorld world,
            ServerPlayerEntity player,
            OreInventoryState inventory,
            List<BlockPos> targets,
            BlockPos center,
            float luckMultiplier,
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
                OreRegistry.OreDefinition rolled = OreRegistry.rollLayerOre(random, luckMultiplier);
                if (rolled.isProtected()) {
                    // Protected ore: reveal it instead of destroying it in the blast
                    world.setBlockState(target, rolled.block().getDefaultState(), Block.NOTIFY_LISTENERS);
                    announceProtectedOre(world, player, rolled, target);
                    continue;
                }
                world.setBlockState(target, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                inventory.addOre(playerId, rolled.id(), 1);
                minedPositions.add(target.toImmutable());
                brokenCount++;
            } else {
                OreRegistry.OreDefinition ore = OreRegistry.getByBlock(state.getBlock());
                if (ore == null) continue;
                if (ore.isProtected()) {
                    // Never destroy already-exposed protected ores with AoE
                    continue;
                }
                world.setBlockState(target, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                inventory.addOre(playerId, ore.id(), 1);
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
                    0.5f,
                    1.3f
            );
            world.spawnParticles(
                    ParticleTypes.EXPLOSION,
                    center.getX() + 0.5,
                    center.getY() + 0.5,
                    center.getZ() + 0.5,
                    3, 0.4, 0.4, 0.4, 0.0
            );
        }
    }

    private static void announceProtectedOre(
            ServerWorld world,
            ServerPlayerEntity player,
            OreRegistry.OreDefinition ore,
            BlockPos pos
    ) {
        String code = "§" + ore.tier().getChatFormatting().getCode();
        player.sendMessage(
                Text.literal("§d✦ " + code + ore.displayName().toUpperCase()
                        + " §d✦ §f[" + ore.tier().getDisplayName() + "] §7("
                        + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")"),
                false
        );
        world.playSound(
                null,
                player.getBlockPos(),
                SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                SoundCategory.PLAYERS,
                1.0f,
                0.5f
        );
    }
}