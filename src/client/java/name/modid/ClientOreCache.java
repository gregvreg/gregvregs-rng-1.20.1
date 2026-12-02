package name.modid;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client-side cache of synced virtual ore inventory (Normal/Ionized/Spectral),
 * active Topbar Server Event, 10-second Top-Center Spawn Banner, mine capacity, and pinned recipe.
 */
public class ClientOreCache {

    public static class SpawnBanner {
        public final String title;
        public final String subtitle;
        public final int color;
        public final int totalTicks;
        public final int priority;
        public int remainingTicks;

        public SpawnBanner(String title, String subtitle, int color, int durationTicks, int priority) {
            this.title = title;
            this.subtitle = subtitle;
            this.color = color;
            this.totalTicks = Math.max(1, durationTicks);
            this.priority = priority;
            this.remainingTicks = this.totalTicks;
        }
    }

    private static Map<String, Long> ores = Collections.emptyMap();
    private static long totalMined = 0L;

    private static ServerEventManager.ServerEventType activeEvent = ServerEventManager.ServerEventType.NONE;
    private static int eventRemainingSeconds = 0;
    private static float mineCapacityRatio = 0.0f;
    private static int luckBoostSeconds = 0;

    private static SpawnBanner activeBanner = null;
    private static String pinnedPickaxeId = null;

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.SYNC_ORES_PACKET, (client, handler, buf, responseSender) -> {
            long mined = buf.readVarLong();
            int size = buf.readVarInt();
            Map<String, Long> received = new LinkedHashMap<>(size);
            for (int i = 0; i < size; i++) {
                String oreKey = buf.readString();
                long count = buf.readVarLong();
                received.put(oreKey, count);
            }
            client.execute(() -> {
                totalMined = mined;
                ores = Collections.unmodifiableMap(received);
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.SYNC_EVENT_PACKET, (client, handler, buf, responseSender) -> {
            String eventId = buf.readString();
            int remainingSec = buf.readVarInt();
            float capacityRatio = buf.readFloat();
            int luckSec = buf.readVarInt();
            client.execute(() -> {
                activeEvent = ServerEventManager.ServerEventType.byId(eventId);
                eventRemainingSeconds = remainingSec;
                mineCapacityRatio = capacityRatio;
                luckBoostSeconds = luckSec;
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.SPAWN_BANNER_PACKET, (client, handler, buf, responseSender) -> {
            String title = buf.readString();
            String subtitle = buf.readString();
            int color = buf.readInt();
            int durationTicks = buf.readVarInt();
            int priority = buf.readVarInt();
            client.execute(() -> {
                // Only replace an active banner if the new ore is at least as rare!
                if (activeBanner == null || activeBanner.remainingTicks <= 0 || priority >= activeBanner.priority) {
                    activeBanner = new SpawnBanner(title, subtitle, color, durationTicks, priority);
                }
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (activeBanner != null) {
                activeBanner.remainingTicks--;
                if (activeBanner.remainingTicks <= 0) {
                    activeBanner = null;
                }
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            totalMined = 0L;
            ores = Collections.emptyMap();
            activeEvent = ServerEventManager.ServerEventType.NONE;
            eventRemainingSeconds = 0;
            mineCapacityRatio = 0.0f;
            activeBanner = null;
            pinnedPickaxeId = null;
        });
    }

    public static void sendCraftRequest(String pickaxeId) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(pickaxeId);
        ClientPlayNetworking.send(ModNetworking.CRAFT_PICKAXE_PACKET, buf);
    }

    public static void sendCraftItemRequest(String itemId, int times) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(itemId);
        buf.writeVarInt(times);
        ClientPlayNetworking.send(ModNetworking.CRAFT_ITEM_PACKET, buf);
    }

    public static void sendWithdrawOreRequest(String oreId, OreVariant variant) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(oreId);
        buf.writeVarInt(variant.ordinal());
        ClientPlayNetworking.send(ModNetworking.WITHDRAW_ORE_PACKET, buf);
    }

    public static void sendTeleportWorldRequest(String worldId) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(worldId);
        ClientPlayNetworking.send(ModNetworking.TELEPORT_WORLD_PACKET, buf);
    }

    public static long getCount(String oreId, OreVariant variant) {
        return ores.getOrDefault(variant.storageKey(oreId), 0L);
    }

    public static long getTotalCount(String oreId) {
        return getCount(oreId, OreVariant.NORMAL)
                + getCount(oreId, OreVariant.IONIZED)
                + getCount(oreId, OreVariant.SPECTRAL);
    }

    public static long getTotalMined() { return totalMined; }
    public static ServerEventManager.ServerEventType getActiveEvent() { return activeEvent; }
    public static int getEventRemainingSeconds() { return eventRemainingSeconds; }
    public static float getMineCapacityRatio() { return mineCapacityRatio; }
    public static int getLuckBoostSeconds() { return luckBoostSeconds; }
    public static SpawnBanner getActiveBanner() { return activeBanner; }
    public static String getPinnedPickaxeId() { return pinnedPickaxeId; }
    public static void setPinnedPickaxeId(String pickaxeId) { pinnedPickaxeId = pickaxeId; }

    public static boolean canCraft(ModPickaxes.PickaxeRecipe recipe) {
        for (ModPickaxes.RecipeIngredient ing : recipe.ingredients()) {
            if (getCount(ing.oreId(), ing.variant()) < ing.amount()) {
                return false;
            }
        }
        return true;
    }

    public static boolean canCraftItem(ModItems.CraftableItemRecipe recipe, int times) {
        for (ModPickaxes.RecipeIngredient ing : recipe.ingredients()) {
            if (getCount(ing.oreId(), ing.variant()) < ing.amount() * times) {
                return false;
            }
        }
        return true;
    }

    public static int getDiscoveredOreCount() {
        int count = 0;
        for (OreRegistry.OreDefinition ore : OreRegistry.getAll()) {
            if (getTotalCount(ore.id()) > 0) count++;
        }
        return count;
    }
}
