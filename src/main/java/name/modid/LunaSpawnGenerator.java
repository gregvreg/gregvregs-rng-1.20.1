package name.modid;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;

import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

/**
 * Manages persistent Luna Refuge world state: one-time spawn structure placement,
 * excavated block counter, Mine Capacity, and full Mine Reset.
 */
public class LunaSpawnGenerator {

    private static final String STATE_NAME = GregvregsRng.MOD_ID + "_luna_world_state";
    public static final long DEFAULT_MINE_CAPACITY = 50_000L;

    public static class LunaWorldState extends PersistentState {
        public boolean spawnGenerated = false;
        public long mineExcavated = 0L;
        public final Set<Long> touchedChunks = new HashSet<>();

        public void recordExcavated(ServerWorld world, BlockPos pos, long count) {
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
            long[] chunkArray = touchedChunks.stream().mapToLong(Long::longValue).toArray();
            nbt.putLongArray("touched_chunks", chunkArray);
            return nbt;
        }

        public static LunaWorldState createFromNbt(NbtCompound nbt) {
            LunaWorldState state = new LunaWorldState();
            state.spawnGenerated = nbt.getBoolean("spawn_generated");
            state.mineExcavated = nbt.getLong("mine_excavated");
            for (long packed : nbt.getLongArray("touched_chunks")) {
                state.touchedChunks.add(packed);
            }
            return state;
        }
    }

    public static LunaWorldState getState(ServerWorld lunaWorld) {
        return lunaWorld.getPersistentStateManager().getOrCreate(
                LunaWorldState::createFromNbt,
                LunaWorldState::new,
                STATE_NAME
        );
    }

    public static void register() {
        ServerWorldEvents.LOAD.register((server, world) -> {
            if (!world.getRegistryKey().equals(ItemTeleport.LUNA_REFUGE_KEY)) return;
            LunaWorldState state = getState(world);
            if (!state.spawnGenerated) {
                if (placeSpawnStructure(world)) {
                    state.spawnGenerated = true;
                    state.markDirty();
                }
            }
        });
    }

    public static boolean placeSpawnStructure(ServerWorld world) {
        try (InputStream stream = LunaSpawnGenerator.class.getResourceAsStream(
                "/data/gregvregs_rng/structures/luna_spawn.nbt"
        )) {
            if (stream == null) {
                GregvregsRng.LOGGER.error("luna_spawn.nbt not found!");
                return false;
            }

            NbtCompound nbt = NbtIo.readCompressed(stream);
            StructureTemplate template = world.getServer().getStructureTemplateManager()
                    .createTemplate(nbt);

            BlockPos pos = new BlockPos(
                    -template.getSize().getX() / 2,
                    63,
                    -template.getSize().getZ() / 2
            );

            StructurePlacementData placementData = new StructurePlacementData();
            template.place(world, pos, pos, placementData, world.getRandom(), 2);
            GregvregsRng.LOGGER.info("Luna Refuge spawn structure placed.");
            return true;
        } catch (Exception e) {
            GregvregsRng.LOGGER.error("Error placing luna_spawn: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Resets the Luna Refuge mine: teleports all players in the dimension safely to spawn,
     * restores all touched chunks to unrevealed_rock + Moon Stone surface, and re-places spawn.
     */
    public static int resetMine(ServerWorld lunaWorld) {
        LunaWorldState state = getState(lunaWorld);

        // Teleport all players currently in Luna Refuge back to spawn
        for (ServerPlayerEntity player : lunaWorld.getPlayers()) {
            player.teleport(lunaWorld, 0.5, 66.0, 0.5, player.getYaw(), player.getPitch());
            player.sendMessage(Text.literal("§e⟳ [MINE RESET] §fLuna Refuge has been regenerated!"), false);
            lunaWorld.playSound(null, player.getBlockPos(),
                    SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 1.2f);
        }

        int chunksReset = 0;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        var unrevealedState = ModBlocks.UNREVEALED_ROCK.getDefaultState();
        var surfaceState = ModBlocks.MOON_STONE.getDefaultState();
        var bedrockState = Blocks.BEDROCK.getDefaultState();

        for (long packedChunk : state.touchedChunks) {
            int cx = ChunkPos.getPackedX(packedChunk);
            int cz = ChunkPos.getPackedZ(packedChunk);
            int startX = cx << 4;
            int startZ = cz << 4;

            for (int x = startX; x < startX + 16; x++) {
                for (int z = startZ; z < startZ + 16; z++) {
                    mutable.set(x, -512, z);
                    lunaWorld.setBlockState(mutable, bedrockState, Block.NOTIFY_LISTENERS);
                    for (int y = RngMiningListener.MIN_MINE_Y; y < RngMiningListener.SURFACE_Y; y++) {
                        mutable.set(x, y, z);
                        if (!lunaWorld.getBlockState(mutable).isOf(ModBlocks.UNREVEALED_ROCK)) {
                            lunaWorld.setBlockState(mutable, unrevealedState, Block.NOTIFY_LISTENERS);
                        }
                    }
                    mutable.set(x, RngMiningListener.SURFACE_Y, z);
                    if (!lunaWorld.getBlockState(mutable).isOf(ModBlocks.MOON_STONE)) {
                        lunaWorld.setBlockState(mutable, surfaceState, Block.NOTIFY_LISTENERS);
                    }
                }
            }
            chunksReset++;
        }

        placeSpawnStructure(lunaWorld);

        state.mineExcavated = 0L;
        state.touchedChunks.clear();
        state.markDirty();
        ModNetworking.syncEventToAll(lunaWorld.getServer());
        return chunksReset;
    }
}