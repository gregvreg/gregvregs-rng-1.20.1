package name.modid;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client-side cache of the local player's virtual ore inventory, synced via ModNetworking.
 */
public class ClientOreCache {

    private static Map<String, Long> ores = Collections.emptyMap();
    private static long totalMined = 0L;

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.SYNC_ORES_PACKET, (client, handler, buf, responseSender) -> {
            long mined = buf.readVarLong();
            int size = buf.readVarInt();
            Map<String, Long> received = new LinkedHashMap<>(size);
            for (int i = 0; i < size; i++) {
                String oreId = buf.readString();
                long count = buf.readVarLong();
                received.put(oreId, count);
            }
            client.execute(() -> {
                totalMined = mined;
                ores = Collections.unmodifiableMap(received);
            });
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            totalMined = 0L;
            ores = Collections.emptyMap();
        });
    }

    public static Map<String, Long> getOres() {
        return ores;
    }

    public static long getCount(String oreId) {
        return ores.getOrDefault(oreId, 0L);
    }

    public static long getTotalMined() {
        return totalMined;
    }
}
