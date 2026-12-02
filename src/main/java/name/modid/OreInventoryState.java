package name.modid;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Persistent per-player virtual ore inventory stored in the Overworld's PersistentStateManager.
 * Supports Normal, Ionized ("id#ionized"), and Spectral ("id#spectral") long counters
 * as well as server-authoritative crafting consumption.
 */
public class OreInventoryState extends PersistentState {

    private static final String DATA_NAME = GregvregsRng.MOD_ID + "_ore_inventory";

    private final Map<UUID, Map<String, Long>> playerOres = new HashMap<>();
    private final Map<UUID, Long> blocksMined = new HashMap<>();
    private final java.util.Set<UUID> receivedStarterGuide = new java.util.HashSet<>();

    public boolean hasReceivedStarterGuide(UUID playerId) {
        return receivedStarterGuide.contains(playerId);
    }

    public void markStarterGuideReceived(UUID playerId) {
        if (receivedStarterGuide.add(playerId)) {
            markDirty();
        }
    }

    public static OreInventoryState get(MinecraftServer server) {
        ServerWorld overworld = server.getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(
                OreInventoryState::createFromNbt,
                OreInventoryState::new,
                DATA_NAME
        );
    }

    public void addOre(UUID playerId, String oreId, OreVariant variant, long amount) {
        if (amount <= 0) return;
        String key = variant.storageKey(oreId);
        Map<String, Long> ores = playerOres.computeIfAbsent(playerId, k -> new LinkedHashMap<>());
        ores.merge(key, amount, Long::sum);
        blocksMined.merge(playerId, amount, Long::sum);
        markDirty();
    }

    public long getOreCount(UUID playerId, String oreId, OreVariant variant) {
        Map<String, Long> ores = playerOres.get(playerId);
        return ores == null ? 0L : ores.getOrDefault(variant.storageKey(oreId), 0L);
    }

    public boolean hasIngredients(UUID playerId, List<ModPickaxes.RecipeIngredient> ingredients) {
        for (ModPickaxes.RecipeIngredient ing : ingredients) {
            if (getOreCount(playerId, ing.oreId(), ing.variant()) < ing.amount()) {
                return false;
            }
        }
        return true;
    }

    public boolean consumeIngredients(UUID playerId, List<ModPickaxes.RecipeIngredient> ingredients) {
        if (!hasIngredients(playerId, ingredients)) return false;
        Map<String, Long> ores = playerOres.get(playerId);
        if (ores == null) return false;

        for (ModPickaxes.RecipeIngredient ing : ingredients) {
            String key = ing.storageKey();
            long remaining = ores.getOrDefault(key, 0L) - ing.amount();
            if (remaining <= 0) {
                ores.remove(key);
            } else {
                ores.put(key, remaining);
            }
        }
        markDirty();
        return true;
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
        net.minecraft.nbt.NbtList guideList = new net.minecraft.nbt.NbtList();
        for (UUID uid : receivedStarterGuide) {
            guideList.add(net.minecraft.nbt.NbtString.of(uid.toString()));
        }
        nbt.put("starter_guide_received", guideList);
        return nbt;
    }

    public static OreInventoryState createFromNbt(NbtCompound nbt) {
        OreInventoryState state = new OreInventoryState();
        net.minecraft.nbt.NbtList guideList = nbt.getList("starter_guide_received", net.minecraft.nbt.NbtElement.STRING_TYPE);
        for (int i = 0; i < guideList.size(); i++) {
            try {
                state.receivedStarterGuide.add(UUID.fromString(guideList.getString(i)));
            } catch (IllegalArgumentException ignored) {}
        }
        NbtCompound playersTag = nbt.getCompound("players");
        for (String uuidKey : playersTag.getKeys()) {
            try {
                UUID uuid = UUID.fromString(uuidKey);
                NbtCompound playerTag = playersTag.getCompound(uuidKey);
                state.blocksMined.put(uuid, playerTag.getLong("blocks_mined"));

                NbtCompound oresTag = playerTag.getCompound("ores");
                Map<String, Long> ores = new LinkedHashMap<>();
                for (String oreKey : oresTag.getKeys()) {
                    ores.put(oreKey, oresTag.getLong(oreKey));
                }
                state.playerOres.put(uuid, ores);
            } catch (IllegalArgumentException ignored) {
                GregvregsRng.LOGGER.warn("Ignoring invalid player UUID in OreInventoryState: {}", uuidKey);
            }
        }
        return state;
    }
}
