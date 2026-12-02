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
 * Generates and persists the grand World 1 (Natura) spawn inspired by REx: Reincarnated:
 * - Colossal 85-block-tall Pale World Tree with 10 sweeping root arches & lush multi-tier canopy
 * - Golden-lit hollow cathedral interior with hanging roots & mine pit directly under the tree
 * - Grand radius-22 patterned cobblestone plaza, octagonal Dark-Oak Gazebo & 10 street lanterns
 * - Surrounding Natura village cottages, Western dark-stone castle keep, crystal pond & forest grove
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
            GregvregsRng.LOGGER.info("World 1 (Natura) Grand Great World Tree spawn generated!");
        }
    }

    public static void buildNaturaSpawn(ServerWorld world) {
        int surfaceY = RngMiningListener.SURFACE_Y; // 62
        int treeX = 0, treeZ = -10;
        int plazaX = 0, plazaZ = 18;

        BlockState air = Blocks.AIR.getDefaultState();
        BlockState plazaTile = Blocks.DEEPSLATE_TILES.getDefaultState();
        BlockState plazaBrick = Blocks.DEEPSLATE_BRICKS.getDefaultState();
        BlockState plazaRim = Blocks.POLISHED_ANDESITE.getDefaultState();
        BlockState paleBark = Blocks.SMOOTH_SANDSTONE.getDefaultState();
        BlockState paleBark2 = Blocks.STRIPPED_BIRCH_LOG.getDefaultState();
        BlockState paleBone = Blocks.BONE_BLOCK.getDefaultState();
        BlockState goldenRoot = Blocks.STRIPPED_OAK_LOG.getDefaultState();
        BlockState glow = Blocks.SHROOMLIGHT.getDefaultState();
        BlockState darkWood = Blocks.DARK_OAK_PLANKS.getDefaultState();
        BlockState darkLog = Blocks.DARK_OAK_LOG.getDefaultState();
        BlockState darkSlab = Blocks.DARK_OAK_SLAB.getDefaultState();
        BlockState darkFence = Blocks.DARK_OAK_FENCE.getDefaultState();
        BlockState lantern = Blocks.LANTERN.getDefaultState();
        BlockState oakLeaves = Blocks.OAK_LEAVES.getDefaultState()
                .with(net.minecraft.block.LeavesBlock.PERSISTENT, true);
        BlockState azaleaLeaves = Blocks.FLOWERING_AZALEA_LEAVES.getDefaultState()
                .with(net.minecraft.block.LeavesBlock.PERSISTENT, true);

        BlockPos.Mutable pos = new BlockPos.Mutable();

        // 0. Scrub any vanilla surface lava lakes / fire in the spawn valley so the Great Tree NEVER burns!
        BlockState grass = Blocks.GRASS_BLOCK.getDefaultState();
        BlockState unrevealed = ModBlocks.UNREVEALED_ROCK.getDefaultState();
        for (int sx = -48; sx <= 48; sx++) {
            for (int sz = -46; sz <= 52; sz++) {
                for (int sy = surfaceY - 4; sy <= surfaceY + 8; sy++) {
                    pos.set(sx, sy, sz);
                    BlockState existing = world.getBlockState(pos);
                    if (existing.isOf(Blocks.LAVA) || existing.isOf(Blocks.FIRE) || existing.isOf(Blocks.SOUL_FIRE)) {
                        if (sy < surfaceY) {
                            world.setBlockState(pos, unrevealed, Block.NOTIFY_LISTENERS);
                        } else if (sy == surfaceY) {
                            world.setBlockState(pos, grass, Block.NOTIFY_LISTENERS);
                        } else {
                            world.setBlockState(pos, air, Block.NOTIFY_LISTENERS);
                        }
                    }
                }
            }
        }

        // 1. Grand patterned circular cobblestone plaza at (0, 62, 18), radius 21
        for (int dx = -22; dx <= 22; dx++) {
            for (int dz = -22; dz <= 22; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= 21.5) {
                    pos.set(plazaX + dx, surfaceY, plazaZ + dz);
                    if (d >= 20.2 || Math.abs(d - 11.5) < 0.7) {
                        world.setBlockState(pos, plazaRim, Block.NOTIFY_LISTENERS);
                    } else {
                        world.setBlockState(pos, ((dx + dz) & 1) == 0 ? plazaTile : plazaBrick, Block.NOTIFY_LISTENERS);
                    }
                }
            }
        }
        // Grand royal walkway connecting plaza straight into the Great Tree doorway
        for (int z = -3; z <= 10; z++) {
            for (int x = -4; x <= 4; x++) {
                pos.set(x, surfaceY, z);
                world.setBlockState(pos, Math.abs(x) == 4 ? plazaRim : (((x + z) & 1) == 0 ? plazaTile : plazaBrick), Block.NOTIFY_LISTENERS);
            }
        }

        // 2. COLOSSAL 85-BLOCK-TALL PALE WORLD TREE at (0, 62, -10) (Y=62..147)
        for (int dy = 0; dy <= 85; dy++) {
            int y = surfaceY + dy;
            double frac = dy / 85.0;
            double outerR = 4.8 + Math.pow(1.0 - frac, 1.9) * 9.5; // r=14.3 at base -> r=4.8 at top
            double innerHollowR = dy <= 18 ? Math.max(0.0, 8.2 - dy * 0.28) : 0.0;
            int rInt = (int) Math.ceil(outerR) + 2;

            for (int dx = -rInt; dx <= rInt; dx++) {
                for (int dz = -rInt; dz <= rInt; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    double angle = Math.atan2(dz, dx);
                    double ridge = Math.sin(angle * 6.0 + dy * 0.05) * 1.15;
                    if (d <= outerR + ridge) {
                        boolean inDoorway = (dy >= 1 && dy <= 12 && Math.abs(dx) <= 4 && dz >= 0);
                        boolean inHollow = (dy >= 1 && dy <= 17 && d < innerHollowR);
                        pos.set(treeX + dx, y, treeZ + dz);
                        if (inDoorway || inHollow) {
                            world.setBlockState(pos, air, Block.NOTIFY_LISTENERS);
                        } else {
                            boolean nearHollowWall = (dy >= 1 && dy <= 17 && d < innerHollowR + 1.5);
                            if (nearHollowWall && ((dx + dy + dz) % 6 == 0)) {
                                world.setBlockState(pos, glow, Block.NOTIFY_LISTENERS);
                            } else if (nearHollowWall) {
                                world.setBlockState(pos, goldenRoot, Block.NOTIFY_LISTENERS);
                            } else {
                                int pat = Math.abs(dx + dy * 2 + dz) % 7;
                                BlockState bark = pat == 0 ? paleBone : (pat <= 2 ? paleBark2 : paleBark);
                                world.setBlockState(pos, bark, Block.NOTIFY_LISTENERS);
                            }
                        }
                    }
                }
            }
        }

        // Hanging golden roots inside the hollow cathedral ceiling
        int[][] hangingRoots = {{-4,-7},{4,-7},{-3,-13},{3,-13},{0,-15},{-5,-11},{5,-11},{-2,-8},{2,-8}};
        for (int i = 0; i < hangingRoots.length; i++) {
            int rx = hangingRoots[i][0], rz = hangingRoots[i][1];
            int len = 5 + (i % 5);
            for (int k = 0; k < len; k++) {
                pos.set(rx, surfaceY + 17 - k, rz);
                world.setBlockState(pos, k == len - 1 ? glow : Blocks.OAK_FENCE.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
        }

        // 3. 10 Massive Sweeping Pale Root Arches reaching across the valley (never crossing the Gazebo or Walkway!)
        for (int rIdx = 0; rIdx < 10; rIdx++) {
            double a = rIdx * (Math.PI * 2.0 / 10.0) + 0.32;
            // Skip the direct South sector aimed straight at the Gazebo & royal walkway
            double sinA = Math.sin(a);
            double cosA = Math.cos(a);
            if (sinA > 0.85 && Math.abs(cosA) < 0.45) continue;

            for (int step = 8; step <= 38; step++) {
                double frac = (step - 8) / 30.0;
                int rx = treeX + (int) Math.round(cosA * step);
                int rz = treeZ + (int) Math.round(sinA * step);
                int ry = surfaceY + (int) Math.round(Math.sin(frac * Math.PI) * 10.5 + (1.0 - frac) * 5.5);
                int thick = frac < 0.35 ? 2 : 1;
                for (int ox = -thick; ox <= thick; ox++) {
                    for (int oy = 0; oy <= thick; oy++) {
                        for (int oz = -thick; oz <= thick; oz++) {
                            if (ox * ox + oz * oz <= thick * thick + 1) {
                                int px = rx + ox;
                                int pz = rz + oz;
                                // Never place root blocks inside the Gazebo (0, 18, r=8) or royal walkway
                                int gdx = px - plazaX;
                                int gdz = pz - plazaZ;
                                if (gdx * gdx + gdz * gdz <= 64) continue;
                                if (pz >= -2 && pz <= 16 && Math.abs(px) <= 5) continue;
                                pos.set(px, ry + oy, pz);
                                world.setBlockState(pos, ((ox + oy) & 1) == 0 ? paleBark : paleBark2, Block.NOTIFY_LISTENERS);
                            }
                        }
                    }
                }
            }
        }

        // 4. Grand Multi-Tier Canopy Branches & Leaves (Y=130..158)
        for (int i = 0; i < 12; i++) {
            double a = i * (Math.PI / 6.0);
            int tierOff = (i % 2) * 8;
            for (int step = 4; step <= 26; step++) {
                int bx = treeX + (int) Math.round(Math.cos(a) * step);
                int bz = treeZ + (int) Math.round(Math.sin(a) * step);
                int by = surfaceY + 72 + tierOff + (step / 3);
                pos.set(bx, by, bz);
                world.setBlockState(pos, paleBark, Block.NOTIFY_LISTENERS);
                if (step >= 8) {
                    for (int lx = -4; lx <= 4; lx++) {
                        for (int ly = -1; ly <= 3; ly++) {
                            for (int lz = -4; lz <= 4; lz++) {
                                if (lx * lx + ly * ly * 2 + lz * lz <= 15) {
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

        // 5. THE MINE PIT DIRECTLY UNDER THE GREAT TREE (radius 7 at (0, 62, -10))!
        BlockState naturaStone = ModBlocks.NATURA_STONE.getDefaultState();
        BlockState copperQ = ModBlocks.COPPER_QUARTZ.getDefaultState();
        BlockState amber = ModBlocks.AMBER_SHARD.getDefaultState();
        BlockState emerald = ModBlocks.EMERALD_VEIN.getDefaultState();
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                int dSq = dx * dx + dz * dz;
                pos.set(treeX + dx, surfaceY, treeZ + dz);
                if (dSq <= 48) {
                    int h = Math.abs(dx * 31 + dz * 17) % 23;
                    BlockState pit = h == 0 ? amber : (h == 1 ? emerald : (h == 2 ? copperQ : naturaStone));
                    world.setBlockState(pos, pit, Block.NOTIFY_LISTENERS);
                } else if (dSq <= 60) {
                    world.setBlockState(pos, Blocks.POLISHED_DEEPSLATE.getDefaultState(), Block.NOTIFY_LISTENERS);
                }
            }
        }

        // 6. Grand Octagonal Dark-Oak Gazebo at (0, 63, 18)
        int gx = 0, gz = 18;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (Math.abs(dx) + Math.abs(dz) <= 6) {
                    pos.set(gx + dx, surfaceY, gz + dz);
                    world.setBlockState(pos, darkWood, Block.NOTIFY_LISTENERS);
                }
            }
        }
        int[][] gPosts = {{-4,-1},{-4,1},{4,-1},{4,1},{-1,-4},{1,-4},{-1,4},{1,4}};
        for (int[] gp : gPosts) {
            for (int y = 1; y <= 5; y++) {
                pos.set(gx + gp[0], surfaceY + y, gz + gp[1]);
                world.setBlockState(pos, darkLog, Block.NOTIFY_LISTENERS);
            }
        }
        for (int layer = 0; layer <= 4; layer++) {
            int rad = 5 - layer;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= rad * 2 - 1) {
                        pos.set(gx + dx, surfaceY + 6 + layer, gz + dz);
                        world.setBlockState(pos, layer == 4 ? darkSlab : darkWood, Block.NOTIFY_LISTENERS);
                    }
                }
            }
        }
        pos.set(gx, surfaceY + 5, gz);
        world.setBlockState(pos, lantern, Block.NOTIFY_LISTENERS);

        // 7. 10 Warm Street Lantern Posts around the grand plaza & royal walkway
        int[][] lanterns = {{-13,12},{13,12},{-15,22},{15,22},{-9,32},{9,32},{-5,6},{5,6},{-5,1},{5,1}};
        for (int[] lp : lanterns) {
            pos.set(lp[0], surfaceY + 1, lp[1]); world.setBlockState(pos, Blocks.STONE_BRICKS.getDefaultState(), Block.NOTIFY_LISTENERS);
            pos.set(lp[0], surfaceY + 2, lp[1]); world.setBlockState(pos, darkFence, Block.NOTIFY_LISTENERS);
            pos.set(lp[0], surfaceY + 3, lp[1]); world.setBlockState(pos, darkFence, Block.NOTIFY_LISTENERS);
            pos.set(lp[0], surfaceY + 4, lp[1]); world.setBlockState(pos, darkFence, Block.NOTIFY_LISTENERS);
            pos.set(lp[0], surfaceY + 5, lp[1]); world.setBlockState(pos, lantern, Block.NOTIFY_LISTENERS);
        }

        // 8. 3 Cozy Timber-Framed Village Cottages on the East/South-East meadow (Screenshot 2!)
        buildCottage(world, 26, surfaceY, 16, Blocks.BRICKS.getDefaultState());
        buildCottage(world, 28, surfaceY, 30, Blocks.SPRUCE_PLANKS.getDefaultState());
        buildCottage(world, 15, surfaceY, 38, Blocks.BRICKS.getDefaultState());

        // 9. Dark-Stone Castle Keep with twin pointed spires on the West side (Screenshot 2 left!)
        buildWesternCastle(world, -32, surfaceY, 12);

        // 10. Crystal Pond with Wooden Bridge on the South-West meadow
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                if (dx * dx / 36.0 + dz * dz / 25.0 <= 1.0) {
                    pos.set(-22 + dx, surfaceY, 32 + dz);
                    world.setBlockState(pos, Blocks.WATER.getDefaultState(), Block.NOTIFY_LISTENERS);
                    pos.set(-22 + dx, surfaceY - 1, 32 + dz);
                    world.setBlockState(pos, Blocks.SAND.getDefaultState(), Block.NOTIFY_LISTENERS);
                }
            }
        }
        for (int x = -28; x <= -16; x++) {
            pos.set(x, surfaceY + 1, 32);
            world.setBlockState(pos, darkSlab, Block.NOTIFY_LISTENERS);
        }

        // 11. Lush Forest Grove around the valley
        int[][] grove = {
                {-26,26},{-32,34},{-14,42},{-4,44},{6,44},{36,22},{38,8},{32,-4},
                {-34,-6},{-26,-24},{24,-22},{12,-30},{-12,-30},{34,36},{-20,6},{20,6}
        };
        for (int[] tr : grove) {
            buildSmallTree(world, tr[0], surfaceY, tr[1], darkLog, oakLeaves);
        }

        // Clear spawn pad at (0, 63, 28) facing North toward Gazebo & 85m Great World Tree
        pos.set(0, surfaceY, 28);
        world.setBlockState(pos, plazaTile, Block.NOTIFY_LISTENERS);
        for (int y = 1; y <= 4; y++) {
            pos.set(0, surfaceY + y, 28);
            world.setBlockState(pos, air, Block.NOTIFY_LISTENERS);
        }
    }

    private static void buildCottage(ServerWorld world, int cx, int sy, int cz, BlockState roof) {
        BlockState wall = Blocks.CALCITE.getDefaultState();
        BlockState beam = Blocks.DARK_OAK_LOG.getDefaultState();
        BlockState window = Blocks.GLOWSTONE.getDefaultState();
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                p.set(cx + dx, sy, cz + dz);
                world.setBlockState(p, Blocks.COBBLESTONE.getDefaultState(), Block.NOTIFY_LISTENERS);
                for (int dy = 1; dy <= 4; dy++) {
                    boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 3;
                    if (!edge) continue;
                    boolean corner = Math.abs(dx) == 4 && Math.abs(dz) == 3;
                    boolean win = dy == 2 && (dx == 0 || dz == 0);
                    p.set(cx + dx, sy + dy, cz + dz);
                    world.setBlockState(p, corner ? beam : (win ? window : wall), Block.NOTIFY_LISTENERS);
                }
            }
        }
        // Pitched gable roof
        for (int r = 0; r <= 4; r++) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -(4 - r); dz <= (4 - r); dz++) {
                    p.set(cx + dx, sy + 5 + r, cz + dz);
                    world.setBlockState(p, roof, Block.NOTIFY_LISTENERS);
                }
            }
        }
    }

    private static void buildWesternCastle(ServerWorld world, int cx, int sy, int cz) {
        BlockState stone = Blocks.DEEPSLATE_BRICKS.getDefaultState();
        BlockState trim = Blocks.POLISHED_DEEPSLATE.getDefaultState();
        BlockState spire = Blocks.DEEPSLATE_TILES.getDefaultState();
        BlockState glow = Blocks.SHROOMLIGHT.getDefaultState();
        BlockPos.Mutable p = new BlockPos.Mutable();
        // Main keep wall
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = 1; dy <= 10; dy++) {
                    boolean edge = Math.abs(dx) == 6 || Math.abs(dz) == 5;
                    if (!edge && dy < 10) continue;
                    boolean win = (dy == 4 || dy == 7) && (dx == 0 || Math.abs(dx) == 3) && edge;
                    p.set(cx + dx, sy + dy, cz + dz);
                    world.setBlockState(p, win ? glow : (dy == 10 ? trim : stone), Block.NOTIFY_LISTENERS);
                }
            }
        }
        // 4 corner pointed castle turrets
        int[][] corners = {{-6,-5},{6,-5},{-6,5},{6,5}};
        for (int[] c : corners) {
            for (int dy = 1; dy <= 16; dy++) {
                for (int ox = -2; ox <= 2; ox++) {
                    for (int oz = -2; oz <= 2; oz++) {
                        if (Math.abs(ox) + Math.abs(oz) <= 3) {
                            p.set(cx + c[0] + ox, sy + dy, cz + c[1] + oz);
                            world.setBlockState(p, dy > 12 ? spire : stone, Block.NOTIFY_LISTENERS);
                        }
                    }
                }
            }
            // Pointed roof tip
            for (int tip = 0; tip <= 4; tip++) {
                int r = Math.max(0, 2 - tip / 2);
                for (int ox = -r; ox <= r; ox++) {
                    for (int oz = -r; oz <= r; oz++) {
                        p.set(cx + c[0] + ox, sy + 17 + tip, cz + c[1] + oz);
                        world.setBlockState(p, spire, Block.NOTIFY_LISTENERS);
                    }
                }
            }
        }
    }

    private static void buildSmallTree(ServerWorld world, int x, int surfaceY, int z, BlockState log, BlockState leaves) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int dy = 1; dy <= 6; dy++) {
            p.set(x, surfaceY + dy, z);
            world.setBlockState(p, log, Block.NOTIFY_LISTENERS);
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = 4; dy <= 8; dy++) {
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
            player.teleport(naturaWorld, 0.5, 63.1, 28.5, 180.0f, 0.0f);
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
                    mutable.set(x, -1200, z);
                    naturaWorld.setBlockState(mutable, bedrock, Block.NOTIFY_LISTENERS);
                    for (int y = RngMiningListener.NATURA_MIN_MINE_Y; y < RngMiningListener.SURFACE_Y; y++) {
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
