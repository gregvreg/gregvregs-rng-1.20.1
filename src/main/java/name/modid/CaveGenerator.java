package name.modid;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

import java.util.HashSet;
import java.util.Set;

/**
 * Carves organic 3D ellipsoidal caves into unrevealed_rock in batch and reveals all cave walls
 * with each CaveType's dedicated base wall block (e.g. Frozen Ice for Frozen Caves) and cave-exclusive ores.
 */
public class CaveGenerator {

    private static final Direction[] DIRECTIONS = Direction.values();

    public static int generateCave(
            ServerWorld world,
            ServerPlayerEntity player,
            BlockPos origin,
            CaveType caveType,
            float caveOreLuck,
            float variantLuckMult
    ) {
        Random random = world.getRandom();
        int rx = caveType.getMinRadius() + random.nextInt(caveType.getMaxRadius() - caveType.getMinRadius() + 1);
        int rz = caveType.getMinRadius() + random.nextInt(caveType.getMaxRadius() - caveType.getMinRadius() + 1);
        int ry = Math.max(3, rx - 1);

        int centerY = Math.min(RngMiningListener.SURFACE_Y - ry - 2,
                Math.max(RngMiningListener.MIN_MINE_Y + ry + 1, origin.getY() - 1));
        BlockPos center = new BlockPos(origin.getX(), centerY, origin.getZ());

        Set<BlockPos> carved = new HashSet<>();
        BlockPos feet = player.getBlockPos();
        BlockPos head = feet.up();

        for (int dx = -rx; dx <= rx; dx++) {
            for (int dy = -ry; dy <= ry; dy++) {
                for (int dz = -rz; dz <= rz; dz++) {
                    double nx = (double) dx / rx;
                    double ny = (double) dy / ry;
                    double nz = (double) dz / rz;
                    double distSq = nx * nx + ny * ny + nz * nz;
                    double noise = (random.nextDouble() - 0.5) * 0.28;
                    if (distSq + noise > 1.0) continue;

                    BlockPos target = center.add(dx, dy, dz);
                    if (target.getY() >= RngMiningListener.SURFACE_Y || target.getY() < RngMiningListener.MIN_MINE_Y) continue;
                    if (target.equals(feet) || target.equals(head)) continue;

                    BlockState state = world.getBlockState(target);
                    if (state.isOf(ModBlocks.UNREVEALED_ROCK)) {
                        world.setBlockState(target, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                        carved.add(target.toImmutable());
                    }
                }
            }
        }

        if (carved.isEmpty()) return 0;

        // Collect unique unrevealed_rock shell blocks forming the cave walls
        Set<BlockPos> shell = new HashSet<>();
        for (BlockPos airPos : carved) {
            for (Direction dir : DIRECTIONS) {
                BlockPos wall = airPos.offset(dir);
                if (wall.getY() > RngMiningListener.SURFACE_Y || wall.getY() < RngMiningListener.MIN_MINE_Y) continue;
                if (world.getBlockState(wall).isOf(ModBlocks.UNREVEALED_ROCK)) {
                    shell.add(wall.toImmutable());
                }
            }
        }

        // Reveal cave walls using the cave's dedicated base block & ore table
        for (BlockPos wallPos : shell) {
            int depth = MineLayer.depthFromY(wallPos.getY());
            OreRegistry.RolledOre rolled = OreRegistry.rollCaveOre(random, depth, caveType, caveOreLuck, variantLuckMult);
            world.setBlockState(wallPos, rolled.ore().block().withVariant(rolled.variant()), Block.NOTIFY_LISTENERS);

            if (rolled.ore().tier().ordinal() >= OreTier.SURREAL.ordinal() || rolled.variant() != OreVariant.NORMAL) {
                RngMiningListener.triggerSpawnEffectsAndBanner(world, player, rolled, wallPos);
            }
        }

        LunaSpawnGenerator.LunaWorldState lunaState = LunaSpawnGenerator.getState(world);
        lunaState.recordExcavated(world, center, carved.size());

        // Show cave discovery on the 10-second Top-Center Banner
        ModNetworking.sendSpawnBanner(
                player,
                "✦ " + caveType.getDisplayName().toUpperCase() + " UNCOVERED!",
                shell.size() + " wall blocks revealed  •  Depth " + MineLayer.depthFromY(center.getY()) + "m",
                caveType.getBannerColor(),
                200
        );

        // Thematic cave sound
        switch (caveType) {
            case FROZEN -> world.playSound(null, center, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 1.0f, 0.7f);
            case GEODE -> world.playSound(null, center, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.2f, 0.9f);
            case PRISMATIC -> world.playSound(null, center, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 1.4f);
            case GILDED -> world.playSound(null, center, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 1.2f);
            default -> world.playSound(null, center, SoundEvents.AMBIENT_CAVE.value(), SoundCategory.PLAYERS, 0.9f, 1.0f);
        }

        return carved.size();
    }
}
