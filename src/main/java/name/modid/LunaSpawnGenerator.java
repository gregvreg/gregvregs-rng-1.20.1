package name.modid;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

import java.io.InputStream;

public class LunaSpawnGenerator {

    private static final String STATE_NAME = GregvregsRng.MOD_ID + "_luna_world_state";

    public static class LunaWorldState extends PersistentState {
        public boolean spawnGenerated = false;

        @Override
        public NbtCompound writeNbt(NbtCompound nbt) {
            nbt.putBoolean("spawn_generated", spawnGenerated);
            return nbt;
        }

        public static LunaWorldState createFromNbt(NbtCompound nbt) {
            LunaWorldState state = new LunaWorldState();
            state.spawnGenerated = nbt.getBoolean("spawn_generated");
            return state;
        }
    }

    public static void register() {
        ServerWorldEvents.LOAD.register((server, world) -> {
            if (!world.getRegistryKey().equals(ItemTeleport.LUNA_REFUGE_KEY)) return;

            LunaWorldState state = world.getPersistentStateManager().getOrCreate(
                    LunaWorldState::createFromNbt,
                    LunaWorldState::new,
                    STATE_NAME
            );
            if (state.spawnGenerated) return;

            try (InputStream stream = LunaSpawnGenerator.class.getResourceAsStream(
                    "/data/gregvregs_rng/structures/luna_spawn.nbt"
            )) {
                if (stream == null) {
                    GregvregsRng.LOGGER.error("luna_spawn.nbt introuvable !");
                    return;
                }

                NbtCompound nbt = NbtIo.readCompressed(stream);
                StructureTemplate template = server.getStructureTemplateManager()
                        .createTemplate(nbt);

                BlockPos pos = new BlockPos(
                        -template.getSize().getX() / 2,
                        63,
                        -template.getSize().getZ() / 2
                );

                StructurePlacementData placementData = new StructurePlacementData();
                template.place(world, pos, pos, placementData, world.getRandom(), 2);

                state.spawnGenerated = true;
                state.markDirty();
                GregvregsRng.LOGGER.info("Luna Spawn généré !");

            } catch (Exception e) {
                GregvregsRng.LOGGER.error("Erreur luna_spawn : {}", e.getMessage());
            }
        });
    }
}