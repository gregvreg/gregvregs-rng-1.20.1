package name.modid;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

import java.util.HashSet;
import java.util.Set;

/**
 * Carves organic 3D ellipsoidal caves strictly IN FRONT OF the player (along their look vector)
 * so the cave opens cleanly ahead without swallowing the player's mining tunnel.
 * Silent discovery (no cave spawn sound) + dedicated cave wall blocks & exclusives.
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
        int ry = Math.max(3, Math.min(rx, rz) - 1);

        // Push the cave center IN FRONT OF the player along their look vector so it never engulfs their tunnel
        Vec3d look = player.getRotationVec(1.0f).normalize();
        int forwardDist = Math.max(rx, rz) + 1;
        int rawCenterX = origin.getX() + (int) Math.round(look.x * forwardDist);
        int rawCenterY = origin.getY() + (int) Math.round(look.y * (ry + 1));
        int rawCenterZ = origin.getZ() + (int) Math.round(look.z * forwardDist);

        int centerY = Math.min(RngMiningListener.SURFACE_Y - ry - 2,
                Math.max(RngMiningListener.MIN_MINE_Y + ry + 1, rawCenterY));
        BlockPos center = new BlockPos(rawCenterX, centerY, rawCenterZ);

        Set<BlockPos> carved = new HashSet<>();
        BlockPos feet = player.getBlockPos();
        BlockPos head = feet.up();

        // Carve a short 2-block entrance doorway from the mined block toward the cave center
        for (int step = 1; step <= 2; step++) {
            BlockPos door = new BlockPos(
                    origin.getX() + (int) Math.round(look.x * step),
                    origin.getY() + (int) Math.round(look.y * step),
                    origin.getZ() + (int) Math.round(look.z * step)
            );
            if (door.getY() < RngMiningListener.SURFACE_Y && door.getY() >= RngMiningListener.MIN_MINE_Y
                    && !door.equals(feet) && !door.equals(head)
                    && world.getBlockState(door).isOf(ModBlocks.UNREVEALED_ROCK)) {
                world.setBlockState(door, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                carved.add(door.toImmutable());
            }
        }

        // Carve the organic 3D ellipsoid strictly into unrevealed_rock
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

        // Reveal cave walls using the cave's dedicated base block & cave-exclusive ore table
        for (BlockPos wallPos : shell) {
            int depth = MineLayer.depthFromY(wallPos.getY());
            OreRegistry.RolledOre rolled = OreRegistry.rollCaveOre(random, depth, caveType, caveOreLuck, variantLuckMult);
            world.setBlockState(wallPos, rolled.ore().block().withVariant(rolled.variant()), Block.NOTIFY_LISTENERS);

            if (rolled.ore().tier().hasSpawnAnnouncement()) {
                RngMiningListener.triggerTierSpawnEffects(world, player, rolled.ore(), wallPos);
            }
        }

        LunaSpawnGenerator.LunaWorldState lunaState = LunaSpawnGenerator.getState(world);
        lunaState.recordExcavated(world, center, carved.size());

        // Silent discovery (no cave spawn sound) — clean actionbar notice only
        String colorCode = "§" + caveType.getFormatting().getCode();
        player.sendMessage(Text.literal(colorCode + "✦ Uncovered a " + caveType.getDisplayName() + "!"), true);

        return carved.size();
    }
}
