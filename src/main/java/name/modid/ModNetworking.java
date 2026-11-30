package name.modid;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.Map;

/**
 * Handles server-to-client synchronization of per-player virtual ore inventory.
 */
public class ModNetworking {

    public static final Identifier SYNC_ORES_PACKET = new Identifier(GregvregsRng.MOD_ID, "sync_ores");

    public static void registerServerEvents() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            syncPlayerOres(handler.getPlayer());
        });
    }

    public static void syncPlayerOres(ServerPlayerEntity player) {
        if (player.getServer() == null) return;
        OreInventoryState state = OreInventoryState.get(player.getServer());
        Map<String, Long> ores = state.getPlayerOres(player.getUuid());
        long totalMined = state.getBlocksMined(player.getUuid());

        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarLong(totalMined);
        buf.writeVarInt(ores.size());
        for (Map.Entry<String, Long> entry : ores.entrySet()) {
            buf.writeString(entry.getKey());
            buf.writeVarLong(entry.getValue());
        }
        ServerPlayNetworking.send(player, SYNC_ORES_PACKET, buf);
    }
}
