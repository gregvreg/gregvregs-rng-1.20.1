package name.modid;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Map;

/**
 * Handles server-to-client synchronization (ores, active server event, mine capacity,
 * 10-second top-center spawn banners) and client-to-server pickaxe crafting requests.
 */
public class ModNetworking {

    public static final Identifier SYNC_ORES_PACKET = new Identifier(GregvregsRng.MOD_ID, "sync_ores");
    public static final Identifier SYNC_EVENT_PACKET = new Identifier(GregvregsRng.MOD_ID, "sync_event");
    public static final Identifier SPAWN_BANNER_PACKET = new Identifier(GregvregsRng.MOD_ID, "spawn_banner");
    public static final Identifier CRAFT_PICKAXE_PACKET = new Identifier(GregvregsRng.MOD_ID, "craft_pickaxe");
    public static final Identifier CRAFT_ITEM_PACKET = new Identifier(GregvregsRng.MOD_ID, "craft_item");
    public static final Identifier WITHDRAW_ORE_PACKET = new Identifier(GregvregsRng.MOD_ID, "withdraw_ore");

    public static void registerServerEvents() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            syncPlayerOres(handler.getPlayer());
            syncEventToPlayer(server, handler.getPlayer());
        });

        ServerPlayNetworking.registerGlobalReceiver(CRAFT_PICKAXE_PACKET, (server, player, handler, buf, responseSender) -> {
            String pickaxeId = buf.readString(64);
            server.execute(() -> handleCraftPickaxe(server, player, pickaxeId));
        });

        ServerPlayNetworking.registerGlobalReceiver(CRAFT_ITEM_PACKET, (server, player, handler, buf, responseSender) -> {
            String itemId = buf.readString(64);
            int times = Math.max(1, Math.min(16, buf.readVarInt()));
            server.execute(() -> handleCraftItem(server, player, itemId, times));
        });

        ServerPlayNetworking.registerGlobalReceiver(WITHDRAW_ORE_PACKET, (server, player, handler, buf, responseSender) -> {
            String oreId = buf.readString(64);
            server.execute(() -> handleWithdrawOre(server, player, oreId));
        });
    }

    private static void handleWithdrawOre(MinecraftServer server, ServerPlayerEntity player, String oreId) {
        OreRegistry.OreDefinition def = OreRegistry.getById(oreId);
        if (def == null) return;

        OreInventoryState state = OreInventoryState.get(server);
        java.util.List<ModPickaxes.RecipeIngredient> cost = java.util.List.of(
                new ModPickaxes.RecipeIngredient(oreId, OreVariant.NORMAL, 1)
        );
        if (!state.consumeIngredients(player.getUuid(), cost)) {
            player.sendMessage(Text.literal("§cYou need at least 1 Normal " + def.displayName() + " to withdraw a display block!"), true);
            return;
        }

        ItemStack blockStack = new ItemStack(def.block(), 1);
        if (!player.getInventory().insertStack(blockStack)) {
            player.dropItem(blockStack, false);
        }

        player.sendMessage(Text.literal("§a✦ Withdrew 1x §e" + def.displayName() + " §a(Placeable Trophy Block)!"), true);
        player.getWorld().playSound(null, player.getBlockPos(),
                SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.8f, 1.2f);
        syncPlayerOres(player);
    }

    private static void handleCraftItem(MinecraftServer server, ServerPlayerEntity player, String itemId, int times) {
        ModItems.CraftableItemRecipe recipe = ModItems.getCraftableRecipe(itemId);
        if (recipe == null) return;

        OreInventoryState state = OreInventoryState.get(server);
        int craftedTimes = 0;
        for (int i = 0; i < times; i++) {
            if (!state.consumeIngredients(player.getUuid(), recipe.ingredients())) {
                break;
            }
            craftedTimes++;
        }

        if (craftedTimes <= 0) {
            player.sendMessage(Text.literal("§cNot enough ores to craft " + recipe.displayName() + "!"), false);
            return;
        }

        int totalOut = recipe.outputCount() * craftedTimes;
        ItemStack crafted = new ItemStack(recipe.item(), totalOut);
        if (!player.getInventory().insertStack(crafted)) {
            player.dropItem(crafted, false);
        }

        String qtySuffix = totalOut > 1 ? " §fx" + totalOut : "";
        player.sendMessage(Text.literal("§a✦ Crafted §b" + recipe.displayName() + qtySuffix + "§a!"), true);
        player.getWorld().playSound(null, player.getBlockPos(),
                SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 0.85f, 1.25f);
        syncPlayerOres(player);
    }

    private static void handleCraftPickaxe(MinecraftServer server, ServerPlayerEntity player, String pickaxeId) {
        ModPickaxes.PickaxeRecipe recipe = ModPickaxes.getRecipe(pickaxeId);
        if (recipe == null) return;

        OreInventoryState state = OreInventoryState.get(server);
        if (!state.consumeIngredients(player.getUuid(), recipe.ingredients())) {
            player.sendMessage(Text.literal("§cNot enough ores to craft " + recipe.displayName() + "!"), false);
            return;
        }

        ItemStack crafted = new ItemStack(recipe.pickaxe());
        if (!player.getInventory().insertStack(crafted)) {
            player.dropItem(crafted, false);
        }

        player.sendMessage(Text.literal("§a✦ Crafted §e" + recipe.displayName() + "§a!"), true);
        player.getWorld().playSound(null, player.getBlockPos(),
                SoundEvents.BLOCK_ANVIL_USE, SoundCategory.PLAYERS, 0.8f, 1.25f);
        syncPlayerOres(player);
    }

    public static void sendSpawnBanner(ServerPlayerEntity player, String title, String subtitle, int color, int durationTicks, int priority) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(title);
        buf.writeString(subtitle);
        buf.writeInt(color);
        buf.writeVarInt(durationTicks);
        buf.writeVarInt(priority);
        ServerPlayNetworking.send(player, SPAWN_BANNER_PACKET, buf);
    }

    public static void broadcastSpawnBanner(MinecraftServer server, String title, String subtitle, int color, int durationTicks, int priority) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            sendSpawnBanner(player, title, subtitle, color, durationTicks, priority);
        }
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
        syncEventToPlayer(player.getServer(), player);
    }

    public static void syncEventToAll(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            syncEventToPlayer(server, player);
        }
    }

    public static void syncEventToPlayer(MinecraftServer server, ServerPlayerEntity player) {
        float mineRatio = 0.0f;
        ServerWorld lunaWorld = server.getWorld(ItemTeleport.LUNA_REFUGE_KEY);
        if (lunaWorld != null) {
            mineRatio = LunaSpawnGenerator.getState(lunaWorld).getCapacityRatio();
        }

        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeString(ServerEventManager.getActiveEvent().getId());
        buf.writeVarInt(ServerEventManager.getRemainingSeconds());
        buf.writeFloat(mineRatio);
        buf.writeVarInt(LunaPlayerQoL.getLuckBoostRemainingSeconds(player.getUuid()));
        ServerPlayNetworking.send(player, SYNC_EVENT_PACKET, buf);
    }
}
