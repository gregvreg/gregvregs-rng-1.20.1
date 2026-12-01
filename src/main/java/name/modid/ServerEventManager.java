package name.modid;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/**
 * Manages timed REx-style Topbar Server Events (Meteor Shower, Ion Storm, Cave Surge).
 */
public class ServerEventManager {

    public enum ServerEventType {
        NONE("none", "None", "", 0xFFFFFFFF, 1.0f, 1.0f, 1.0f, 1.0f),
        METEOR_SHOWER("meteor_shower", "Meteor Shower", "x2.0 Layer Luck", 0xFFFFAA33, 2.0f, 1.0f, 1.0f, 1.0f),
        ION_STORM("ion_storm", "Ion Storm", "x3.0 Ionized & Spectral Chance", 0xFF55FFFF, 1.0f, 3.0f, 1.0f, 1.0f),
        CAVE_SURGE("cave_surge", "Cave Surge", "x2.5 Cave Spawn & Cave Type Luck", 0xFFDD77FF, 1.0f, 1.0f, 2.5f, 2.5f),
        COSMIC_ECLIPSE("cosmic_eclipse", "Cosmic Eclipse", "x3.0 Layer Luck & x2.0 Cave Luck", 0xFFFF55AA, 3.0f, 1.25f, 1.5f, 2.0f),
        PRISMATIC_BLOOM("prismatic_bloom", "Prismatic Bloom", "x4.0 Variant Chance & x1.5 Layer Luck", 0xFF55FFAA, 1.5f, 4.0f, 1.25f, 1.25f);

        private final String id;
        private final String displayName;
        private final String bonusDescription;
        private final int color;
        private final float layerLuckMult;
        private final float variantLuckMult;
        private final float caveSpawnMult;
        private final float caveTypeMult;

        ServerEventType(
                String id,
                String displayName,
                String bonusDescription,
                int color,
                float layerLuckMult,
                float variantLuckMult,
                float caveSpawnMult,
                float caveTypeMult
        ) {
            this.id = id;
            this.displayName = displayName;
            this.bonusDescription = bonusDescription;
            this.color = color;
            this.layerLuckMult = layerLuckMult;
            this.variantLuckMult = variantLuckMult;
            this.caveSpawnMult = caveSpawnMult;
            this.caveTypeMult = caveTypeMult;
        }

        public String getId() { return id; }
        public String getDisplayName() { return displayName; }
        public String getBonusDescription() { return bonusDescription; }
        public int getColor() { return color; }
        public float getLayerLuckMult() { return layerLuckMult; }
        public float getVariantLuckMult() { return variantLuckMult; }
        public float getCaveSpawnMult() { return caveSpawnMult; }
        public float getCaveTypeMult() { return caveTypeMult; }

        public static ServerEventType byId(String id) {
            for (ServerEventType t : values()) {
                if (t.id.equalsIgnoreCase(id)) return t;
            }
            return NONE;
        }
    }

    private static final int DEFAULT_DURATION_TICKS = 5 * 60 * 20; // 5 minutes
    private static final int ROLL_INTERVAL_TICKS = 20; // roll once per second
    private static final int EVENT_CHANCE_PER_SECOND = 480; // ~1 event every 8 minutes on average

    private static ServerEventType activeEvent = ServerEventType.NONE;
    private static int remainingTicks = 0;
    private static int tickCounter = 0;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;

            if (activeEvent != ServerEventType.NONE) {
                remainingTicks--;
                if (remainingTicks <= 0) {
                    ServerEventType ended = activeEvent;
                    activeEvent = ServerEventType.NONE;
                    remainingTicks = 0;
                    broadcast(server, Text.literal("§7[Event] §f" + ended.getDisplayName() + " §7has ended."));
                    ModNetworking.syncEventToAll(server);
                } else if (tickCounter % 20 == 0) {
                    ModNetworking.syncEventToAll(server);
                }
            } else if (tickCounter % ROLL_INTERVAL_TICKS == 0) {
                // Only roll random events when at least one player is online in Luna Refuge
                boolean anyInLuna = false;
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    if (p.getWorld().getRegistryKey().equals(ItemTeleport.LUNA_REFUGE_KEY)) {
                        anyInLuna = true;
                        break;
                    }
                }
                if (anyInLuna && server.getOverworld().getRandom().nextInt(EVENT_CHANCE_PER_SECOND) == 0) {
                    triggerRandomEvent(server);
                }
            }
        });
    }

    public static ServerEventType triggerRandomEvent(MinecraftServer server) {
        if (activeEvent != ServerEventType.NONE) {
            return ServerEventType.NONE;
        }
        ServerEventType[] pool = {
                ServerEventType.METEOR_SHOWER,
                ServerEventType.ION_STORM,
                ServerEventType.CAVE_SURGE,
                ServerEventType.COSMIC_ECLIPSE,
                ServerEventType.PRISMATIC_BLOOM
        };
        ServerEventType chosen = pool[server.getOverworld().getRandom().nextInt(pool.length)];
        startEvent(server, chosen, DEFAULT_DURATION_TICKS);
        return chosen;
    }

    public static void startEvent(MinecraftServer server, ServerEventType type, int durationTicks) {
        activeEvent = type;
        remainingTicks = type == ServerEventType.NONE ? 0 : Math.max(20, durationTicks);
        if (type != ServerEventType.NONE) {
            broadcast(server, Text.literal(
                    "§6★ [SERVER EVENT] §e" + type.getDisplayName()
                            + " §fhas begun! §b(" + type.getBonusDescription() + ")"));
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                player.getWorld().playSound(null, player.getBlockPos(),
                        SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.8f, 1.1f);
            }
        } else {
            broadcast(server, Text.literal("§7[Event] Active server event cleared."));
        }
        ModNetworking.syncEventToAll(server);
    }

    private static void broadcast(MinecraftServer server, Text message) {
        server.getPlayerManager().broadcast(message, false);
    }

    public static ServerEventType getActiveEvent() {
        return activeEvent;
    }

    public static int getRemainingSeconds() {
        return Math.max(0, (remainingTicks + 19) / 20);
    }
}
