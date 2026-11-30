package name.modid;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Persistent per-player virtual ore inventory stored in the server's Overworld PersistentStateManager.
 * Uses long counters (no 64-stack limit) and persists cleanly across world reloads and multiplayer sessions.
 */
public class OreInventoryState extends PersistentState {

    private static final String DATA_NAME = GregvregsRng.MOD_ID + "_ore_inventory";

    private final Map<UUID, Map<String, Long>> playerOres = new HashMap<>();
    private final Map<UUID, Long> blocksMined = new HashMap<>();

    public static OreInventoryState get(MinecraftServer server) {
        ServerWorld overworld = server.getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(
                OreInventoryState::createFromNbt,
                OreInventoryState::new,
                DATA_NAME
        );
    }

    public void addOre(UUID playerId, String oreId, long amount) {
        if (amount <= 0) return;
        Map<String, Long> ores = playerOres.computeIfAbsent(playerId, k -> new LinkedHashMap<>());
        ores.merge(oreId, amount, Long::sum);
        blocksMined.merge(playerId, amount, Long::sum);
        markDirty();
    }

    public long getOreCount(UUID playerId, String oreId) {
        Map<String, Long> ores = playerOres.get(playerId);
        return ores == null ? 0L : ores.getOrDefault(oreId, 0L);
    }

    public Map<String, Long> getPlayerOres(UUID playerId) {
        Map<String, Long> ores = playerOres.get(playerId);
        return ores == null ? Collections.emptyMap() : Collections.unmodifiableMap(ores);
    }

    public long getBlocksMined(UUID playerId) {
        return blocksMined.getOrDefault(playerId, 0L);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound playersTag = new NbtCompound();
        for (Map.Entry<UUID, Map<String, Long>> entry : playerOres.entrySet()) {
            UUID uuid = entry.getKey();
            NbtCompound playerTag = new NbtCompound();
            playerTag.putLong("blocks_mined", blocksMined.getOrDefault(uuid, 0L));

            NbtCompound oresTag = new NbtCompound();
            for (Map.Entry<String, Long> oreEntry : entry.getValue().entrySet()) {
                oresTag.putLong(oreEntry.getKey(), oreEntry.getValue());
            }
            playerTag.put("ores", oresTag);
            playersTag.put(uuid.toString(), playerTag);
        }
        nbt.put("players", playersTag);
        return nbt;
    }

    public static OreInventoryState createFromNbt(NbtCompound nbt) {
        OreInventoryState state = new OreInventoryState();
        NbtCompound playersTag = nbt.getCompound("players");
        for (String uuidKey : playersTag.getKeys()) {
            try {
                UUID uuid = UUID.fromString(uuidKey);
                NbtCompound playerTag = playersTag.getCompound(uuidKey);
                state.blocksMined.put(uuid, playerTag.getLong("blocks_mined"));

                NbtCompound oresTag = playerTag.getCompound("ores");
                Map<String, Long> ores = new LinkedHashMap<>();
                for (String oreId : oresTag.getKeys()) {
                    ores.put(oreId, oresTag.getLong(oreId));
                }
                state.playerOres.put(uuid, ores);
            } catch (IllegalArgumentException ignored) {
                GregvregsRng.LOGGER.warn("Ignoring invalid player UUID in OreInventoryState: {}", uuidKey);
            }
        }
        return state;
    }
}
