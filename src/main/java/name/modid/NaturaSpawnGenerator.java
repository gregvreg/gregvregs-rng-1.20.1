package name.modid;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;

import java.util.HashSet;
import java.util.Set;

/**
 * Generates and persists the iconic World 1 (Natura) spawn inspired by REx: Reincarnated:
 * - Colossal pale World Tree with sweeping roots & hollow golden-lit interior
 * - Mine pit directly under the Great Tree (filled with mineable Natura Stone & starter ores)
 * - Dark cobblestone plaza, octagonal dark-oak Gazebo, warm street lanterns & surrounding grove
 */
public class NaturaSpawnGenerator {

    private static final String STATE_NAME = GregvregsRng.MOD_ID + "_natura_world_state";
    public static final long DEFAULT_MINE_CAPACITY = 50_000L;

    public static class NaturaWorldState extends PersistentState {
        public boolean spawnGenerated = false;
        public long mineExcavated = 0L;
        public final Set<Long> touchedChunks = new HashSet<>();

        public void recordExcavated(BlockPos pos, long count) {
            mineExcavated += count;
            ChunkPos cp = new ChunkPos(pos);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    touchedChunks.add(ChunkPos.toLong(cp.x + dx, cp.z + dz));
                }
            }
            markDirty();
        }

        public float getCapacityRatio() {
            return Math.min(1.0f, (float) mineExcavated / (float) DEFAULT_MINE_CAPACITY);
        }

        @Override
        public NbtCompound writeNbt(NbtCompound nbt) {
            nbt.putBoolean("spawn_generated", spawnGenerated);
            nbt.putLong("mine_excavated", mineExcavated);
            nbt.putLongArray("touched_chunks", touchedChunks.stream().mapToLong(Long::longValue).toArray());
            return nbt;
        }

        public static NaturaWorldState createFromNbt(NbtCompound nbt) {
            NaturaWorldState state = new NaturaWorldState();
            state.spawnGenerated = nbt.getBoolean("spawn_generated");
            state.mineExcavated = nbt.getLong("mine_excavated");
            for (long packed : nbt.getLongArray("touched_chunks")) {
                state.touchedChunks.add(packed);
            }
            return state;
        }
    }

    public static NaturaWorldState getState(ServerWorld naturaWorld) {
        return naturaWorld.getPersistentStateManager().getOrCreate(
                NaturaWorldState::createFromNbt,
                NaturaWorldState::new,
                STATE_NAME
        );
    }

    public static void register() {
        ServerWorldEvents.LOAD.register((server, world) -> {
            if (!world.getRegistryKey().equals(ItemTeleport.NATURA_KEY)) return;
            ensureSpawnGenerated(world);
        });
    }

    public static void ensureSpawnGenerated(ServerWorld world) {
        NaturaWorldState state = getState(world);
        if (!state.spawnGenerated) {
            buildNaturaSpawn(world);
            state.spawnGenerated = true;
            state.markDirty();
            GregvregsRng.LOGGER.info("World 1 (Natura) Great World Tree spawn generated!");
        }
    }

    public static void buildNaturaSpawn(ServerWorld world) {
        int surfaceY = RngMiningListener.SURFACE_Y; // 62
        int treeX = 0, treeZ = -6;
        int plazaX = 0, plazaZ = 16;

        BlockState air = Blocks.AIR.getDefaultState();
        BlockState grass = Blocks.GRASS_BLOCK.getDefaultState();
        BlockState plazaTile = Blocks.DEEPSLATE_TILES.getDefaultState();
        BlockState plazaBrick = Blocks.DEEPSLATE_BRICKS.getDefaultState();
        BlockState paleBark = Blocks.SMOOTH_SANDSTONE.getDefaultState();
        BlockState paleBark2 = Blocks.STRIPPED_BIRCH_LOG.getDefaultState();
        BlockState goldenRoot = Blocks.STRIPPED_OAK_LOG.getDefaultState();
        BlockState glow = Blocks.SHROOMLIGHT.getDefaultState();
        BlockState darkWood = Blocks.DARK_OAK_PLANKS.getDefaultState();
        BlockState darkLog = Blocks.DARK_OAK_LOG.getDefaultState();
        BlockState darkSlab = Blocks.DARK_OAK_SLAB.getDefaultState();
        BlockState darkFence = Blocks.DARK_OAK_FENCE.getDefaultState();
        BlockState lantern = Blocks.LANTERN.getDefaultState();
        BlockState oakLeaves = Blocks.OAK_LEAVES.getDefaultState();
        BlockState azaleaLeaves = Blocks.FLOWERING_AZALEA_LEAVES.getDefaultState();

        BlockPos.Mutable pos = new BlockPos.Mutable();

        // 1. Dark cobblestone circular plaza at (0, 62, 16) + path to Great Tree entrance
        for (int dx = -15; dx <= 15; dx++) {
            for (int dz = -15; dz <= 15; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= 14.5) {
                    pos.set(plazaX + dx, surfaceY, plazaZ + dz);
                    world.setBlockState(pos, ((dx + dz) & 1) == 0 ? plazaTile : plazaBrick, Block.NOTIFY_LISTENERS);
                }
            }
        }
        // Walkway connecting plaza straight into the Great Tree doorway
        for (int z = -2; z <= 10; z++) {
            for (int x = -3; x <= 3; x++) {
                pos.set(x, surfaceY, z);
                world.setBlockState(pos, ((x + z) & 1) == 0 ? plazaTile : plazaBrick, Block.NOTIFY_LISTENERS);
            }
        }

        // 2. Colossal Pale World Tree centered at (0, 62, -6), height 56 blocks (Y=62..118)
        for (int dy = 0; dy <= 56; dy++) {
            int y = surfaceY + dy;
            double frac = dy / 56.0;
            // Wide flaring base (r=11) tapering smoothly to r=4.2
            double outerR = 4.2 + Math.pow(1.0 - frac, 1.8) * 7.2;
            double innerHollowR = dy <= 14 ? Math.max(0.0, 6.2 - dy * 0.25) : 0.0;
            int rInt = (int) Math.ceil(outerR) + 1;

            for (int dx = -rInt; dx <= rInt; dx++) {
                for (int dz = -rInt; dz <= rInt; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    // Organic fluted ridges on trunk
                    double angle = Math.atan2(dz, dx);
                    double ridge = Math.sin(angle * 5.0 + dy * 0.06) * 0.85;
                    if (d <= outerR + ridge) {
                        // Carve grand hollow chamber + South doorway facing the plaza!
                        boolean inDoorway = (dy >= 1 && dy <= 9 && Math.abs(dx) <= 3 && dz >= 0);
                        boolean inHollow = (dy >= 1 && dy <= 13 && d < innerHollowR);
                        pos.set(treeX + dx, y, treeZ + dz);
                        if (inDoorway || inHollow) {
                            world.setBlockState(pos, air, Block.NOTIFY_LISTENERS);
                        } else {
                            // Warm golden interior lining inside the hollow chamber
                            boolean nearHollowWall = (dy >= 1 && dy <= 13 && d < innerHollowR + 1.4);
                            if (nearHollowWall && ((dx + dy + dz) % 7 == 0)) {
                                world.setBlockState(pos, glow, Block.NOTIFY_LISTENERS);
                            } else if (nearHollowWall) {
                                world.setBlockState(pos, goldenRoot, Block.NOTIFY_LISTENERS);
                            } else {
                                world.setBlockState(pos, ((dx + dy + dz) & 3) == 0 ? paleBark2 : paleBark, Block.NOTIFY_LISTENERS);
                            }
                        }
                    }
                }
            }
        }

        // Hanging golden roots inside the hollow Great Tree ceiling (like Screenshot 3!)
        int[][] hangingRoots = {{-3, -4}, {3, -5}, {-2, -9}, {2, -8}, {0, -10}, {-4, -7}, {4, -7}};
        for (int i = 0; i < hangingRoots.length; i++) {
            int rx = hangingRoots[i][0], rz = hangingRoots[i][1];
            int len = 4 + (i % 4);
            for (int k = 0; k < len; k++) {
                pos.set(rx, surfaceY + 13 - k, rz);
                world.setBlockState(pos, k == len - 1 ? glow : Blocks.OAK_FENCE.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
        }

        // 3. Massive Sweeping Pale Roots arching over the plaza & valley (Screenshots 1 & 2!)
        double[] rootAngles = {0.45, 1.15, 2.0, 2.65, 3.55, 4.35, 5.15, 5.85};
        for (double a : rootAngles) {
            for (int step = 6; step <= 26; step++) {
                double frac = (step - 6) / 20.0;
                int rx = treeX + (int) Math.round(Math.cos(a) * step);
                int rz = treeZ + (int) Math.round(Math.sin(a) * step);
                // Arch high over the plaza then dip down into the ground
                int ry = surfaceY + (int) Math.round(Math.sin(frac * Math.PI) * 7.5 + (1.0 - frac) * 4.5);
                int thick = frac < 0.5 ? 2 : 1;
                for (int ox = -thick; ox <= thick; ox++) {
                    for (int oy = 0; oy <= thick; oy++) {
                        for (int oz = -thick; oz <= thick; oz++) {
                            if (ox * ox + oz * oz <= thick * thick + 1) {
                                pos.set(rx + ox, ry + oy, rz + oz);
                                world.setBlockState(pos, ((ox + oy) & 1) == 0 ? paleBark : paleBark2, Block.NOTIFY_LISTENERS);
                            }
                        }
                    }
                }
            }
        }

        // 4. High Canopy Branches & Leaves (Y=105..121)
        for (int i = 0; i < 8; i++) {
            double a = i * (Math.PI / 4.0);
            for (int step = 3; step <= 18; step++) {
                int bx = treeX + (int) Math.round(Math.cos(a) * step);
                int bz = treeZ + (int) Math.round(Math.sin(a) * step);
                int by = surfaceY + 46 + (step / 3);
                pos.set(bx, by, bz);
                world.setBlockState(pos, paleBark, Block.NOTIFY_LISTENERS);
                if (step >= 7) {
                    for (int lx = -3; lx <= 3; lx++) {
                        for (int ly = -1; ly <= 2; ly++) {
                            for (int lz = -3; lz <= 3; lz++) {
                                if (lx * lx + ly * ly * 2 + lz * lz <= 10) {
                                    pos.set(bx + lx, by + ly, bz + lz);
                                    if (world.getBlockState(pos).isAir()) {
                                        world.setBlockState(pos, ((lx + lz) & 3) == 0 ? azaleaLeaves : oakLeaves, Block.NOTIFY_LISTENERS);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. THE MINE PIT RIGHT UNDER THE GREAT TREE (radius 5.5 at (0, 62, -6))!
        BlockState naturaStone = ModBlocks.NATURA_STONE.getDefaultState();
        BlockState amber = ModBlocks.AMBER_SHARD.getDefaultState();
        BlockState emerald = ModBlocks.EMERALD_VEIN.getDefaultState();
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                if (dx * dx + dz * dz <= 30) {
                    pos.set(treeX + dx, surfaceY, treeZ + dz);
                    int hash = Math.abs(dx * 31 + dz * 17) % 19;
                    BlockState pitBlock = hash == 0 ? amber : (hash == 1 ? emerald : naturaStone);
                    world.setBlockState(pos, pitBlock, Block.NOTIFY_LISTENERS);
                }
            }
        }

        // 6. Dark-Oak Octagonal Gazebo / Pavilion on the plaza at (0, 63, 15) (Screenshot 1!)
        int gx = 0, gz = 15;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 5) {
                    pos.set(gx + dx, surfaceY, gz + dz);
                    world.setBlockState(pos, darkWood, Block.NOTIFY_LISTENERS);
                }
            }
        }
        int[][] gazeboPosts = {{-3, -1}, {-3, 1}, {3, -1}, {3, 1}, {-1, -3}, {1, -3}, {-1, 3}, {1, 3}};
        for (int[] gp : gazeboPosts) {
            for (int y = 1; y <= 4; y++) {
                pos.set(gx + gp[0], surfaceY + y, gz + gp[1]);
                world.setBlockState(pos, darkLog, Block.NOTIFY_LISTENERS);
            }
        }
        // Layered pyramidal dark-oak gazebo roof
        for (int layer = 0; layer <= 3; layer++) {
            int rad = 4 - layer;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= rad * 2 - 1) {
                        pos.set(gx + dx, surfaceY + 5 + layer, gz + dz);
                        world.setBlockState(pos, layer == 3 ? darkSlab : darkWood, Block.NOTIFY_LISTENERS);
                    }
                }
            }
        }
        pos.set(gx, surfaceY + 4, gz);
        world.setBlockState(pos, lantern, Block.NOTIFY_LISTENERS);

        // 7. 6 Warm Street Lantern Posts around the plaza (Screenshot 1!)
        int[][] lanterns = {{-9, 10}, {9, 10}, {-10, 20}, {10, 20}, {-5, 26}, {5, 26}};
        for (int[] lp : lanterns) {
            pos.set(lp[0], surfaceY + 1, lp[1]); world.setBlockState(pos, Blocks.STONE_BRICKS.getDefaultState(), Block.NOTIFY_LISTENERS);
            pos.set(lp[0], surfaceY + 2, lp[1]); world.setBlockState(pos, darkFence, Block.NOTIFY_LISTENERS);
            pos.set(lp[0], surfaceY + 3, lp[1]); world.setBlockState(pos, darkFence, Block.NOTIFY_LISTENERS);
            pos.set(lp[0], surfaceY + 4, lp[1]); world.setBlockState(pos, lantern, Block.NOTIFY_LISTENERS);
        }

        // 8. Surrounding cozy dark-oak grove around the valley
        int[][] grove = {{-22, 12}, {-18, 26}, {20, 14}, {22, 26}, {-24, -6}, {24, -4}, {-14, 32}, {14, 32}};
        for (int[] tr : grove) {
            buildSmallTree(world, tr[0], surfaceY, tr[1], darkLog, oakLeaves);
        }

        // Keep spawn point clear & grounded
        pos.set(0, surfaceY, 23);
        world.setBlockState(pos, plazaTile, Block.NOTIFY_LISTENERS);
        for (int y = 1; y <= 3; y++) {
            pos.set(0, surfaceY + y, 23);
            world.setBlockState(pos, air, Block.NOTIFY_LISTENERS);
        }
    }

    private static void buildSmallTree(ServerWorld world, int x, int surfaceY, int z, BlockState log, BlockState leaves) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int dy = 1; dy <= 5; dy++) {
            p.set(x, surfaceY + dy, z);
            world.setBlockState(p, log, Block.NOTIFY_LISTENERS);
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = 4; dy <= 7; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) + (dy - 5) <= 3) {
                        p.set(x + dx, surfaceY + dy, z + dz);
                        if (world.getBlockState(p).isAir()) {
                            world.setBlockState(p, leaves, Block.NOTIFY_LISTENERS);
                        }
                    }
                }
            }
        }
    }

    public static int resetMine(ServerWorld naturaWorld) {
        NaturaWorldState state = getState(naturaWorld);
        for (ServerPlayerEntity player : naturaWorld.getPlayers()) {
            player.teleport(naturaWorld, 0.5, 63.1, 23.5, 180.0f, 0.0f);
            player.sendMessage(Text.literal("§a⟳ [MINE RESET] §fWorld 1 • Natura has been regenerated!"), false);
            naturaWorld.playSound(null, player.getBlockPos(),
                    SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 1.2f);
        }

        int chunksReset = 0;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        BlockState unrevealed = ModBlocks.UNREVEALED_ROCK.getDefaultState();
        BlockState grass = Blocks.GRASS_BLOCK.getDefaultState();
        BlockState bedrock = Blocks.BEDROCK.getDefaultState();

        for (long packed : state.touchedChunks) {
            int startX = ChunkPos.getPackedX(packed) << 4;
            int startZ = ChunkPos.getPackedZ(packed) << 4;
            for (int x = startX; x < startX + 16; x++) {
                for (int z = startZ; z < startZ + 16; z++) {
                    mutable.set(x, -512, z);
                    naturaWorld.setBlockState(mutable, bedrock, Block.NOTIFY_LISTENERS);
                    for (int y = RngMiningListener.MIN_MINE_Y; y < RngMiningListener.SURFACE_Y; y++) {
                        mutable.set(x, y, z);
                        if (!naturaWorld.getBlockState(mutable).isOf(ModBlocks.UNREVEALED_ROCK)) {
                            naturaWorld.setBlockState(mutable, unrevealed, Block.NOTIFY_LISTENERS);
                        }
                    }
                    mutable.set(x, RngMiningListener.SURFACE_Y, z);
                    naturaWorld.setBlockState(mutable, grass, Block.NOTIFY_LISTENERS);
                }
            }
            chunksReset++;
        }

        buildNaturaSpawn(naturaWorld);
        state.mineExcavated = 0L;
        state.touchedChunks.clear();
        state.markDirty();
        ModNetworking.syncEventToAll(naturaWorld.getServer());
        return chunksReset;
    }
}
