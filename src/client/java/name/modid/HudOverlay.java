package name.modid;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HudOverlay {

    public static boolean visible = true;

    private static final int COLOR_TITLE = 0xFFFFFFFF;
    private static final int COLOR_SUB   = 0xFFAAAAAA;
    private static final int COLOR_BG    = 0xAA0B0B14;
    private static final NumberFormat NUM_FMT = NumberFormat.getIntegerInstance(Locale.US);

    public static void register() {
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            if (!visible) return;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) return;

            boolean inLuna = client.player.getWorld().getRegistryKey()
                    .equals(ItemTeleport.LUNA_REFUGE_KEY);
            if (!inLuna) return;

            renderMiningPanel(drawContext, client);
            renderTopbarEvent(drawContext, client);
            renderPinnedRecipe(drawContext, client);
        });
    }

    private static void renderMiningPanel(DrawContext drawContext, MinecraftClient client) {
        List<OreRegistry.OreDefinition> visibleOres = new ArrayList<>();
        for (OreRegistry.OreDefinition ore : OreRegistry.getAll()) {
            if (ClientOreCache.getTotalCount(ore.id()) > 0) {
                visibleOres.add(ore);
                if (visibleOres.size() >= 8) break;
            }
        }

        int depth = MineLayer.depthFromY(client.player.getBlockY());
        MineLayer layer = MineLayer.atDepth(depth);
        long totalMined = ClientOreCache.getTotalMined();
        int minePercent = Math.round(ClientOreCache.getMineCapacityRatio() * 100.0f);

        int x = 8;
        int y = 8;
        int lineH = 11;
        int padding = 4;
        int panelW = 165;

        int contentH = lineH * 3 + 6 + (visibleOres.size() * lineH) + lineH;
        int panelH = padding + contentH + padding;

        drawContext.fill(x - padding, y - padding,
                x + panelW + padding, y + panelH - padding, COLOR_BG);

        drawContext.drawTextWithShadow(client.textRenderer, "§f§lGregvregs RNG", x, y, COLOR_TITLE);
        String resetStr = "§7Mine: §f" + minePercent + "%";
        drawContext.drawTextWithShadow(client.textRenderer, resetStr,
                x + panelW - client.textRenderer.getWidth(resetStr), y, COLOR_SUB);
        y += lineH;

        drawContext.drawTextWithShadow(client.textRenderer,
                "Depth: " + depth + "m  |  ", x, y, COLOR_SUB);
        int prefixW = client.textRenderer.getWidth("Depth: " + depth + "m  |  ");
        drawContext.drawTextWithShadow(client.textRenderer, layer.getDisplayName(), x + prefixW, y, layer.getColor());
        y += lineH;

        drawContext.drawTextWithShadow(client.textRenderer,
                "Mined: " + NUM_FMT.format(totalMined), x, y, COLOR_SUB);
        y += lineH + 1;

        drawContext.fill(x - padding, y, x + panelW + padding, y + 1, 0x55FFFFFF);
        y += 4;

        for (OreRegistry.OreDefinition ore : visibleOres) {
            long total = ClientOreCache.getTotalCount(ore.id());
            long ion = ClientOreCache.getCount(ore.id(), OreVariant.IONIZED);
            long spc = ClientOreCache.getCount(ore.id(), OreVariant.SPECTRAL);

            String suffix = (spc > 0 ? " §d🌌" : "") + (ion > 0 ? " §b⚡" : "");
            drawContext.drawTextWithShadow(client.textRenderer, ore.displayName() + suffix, x, y, ore.hudColor());

            String countStr = NUM_FMT.format(total);
            int textW = client.textRenderer.getWidth(countStr);
            drawContext.drawTextWithShadow(client.textRenderer, countStr, x + panelW - textW, y, ore.hudColor());
            y += lineH;
        }

        drawContext.drawTextWithShadow(client.textRenderer, "§8[G] Menu & Forge   [H] HUD", x, y + 2, 0xFF777777);
    }

    private static void renderTopbarEvent(DrawContext drawContext, MinecraftClient client) {
        ServerEventManager.ServerEventType event = ClientOreCache.getActiveEvent();
        if (event == ServerEventManager.ServerEventType.NONE) return;

        int secs = ClientOreCache.getEventRemainingSeconds();
        String timer = String.format("%02d:%02d", secs / 60, secs % 60);
        String text = "★ " + event.getDisplayName().toUpperCase() + " — " + event.getBonusDescription() + " (" + timer + ")";

        int screenW = client.getWindow().getScaledWidth();
        int textW = client.textRenderer.getWidth(text);
        int boxW = textW + 16;
        int boxX = (screenW - boxW) / 2;
        int boxY = 6;

        drawContext.fill(boxX, boxY, boxX + boxW, boxY + 18, 0xCC121024);
        drawContext.drawBorder(boxX, boxY, boxW, 18, event.getColor());
        drawContext.drawTextWithShadow(client.textRenderer, text, boxX + 8, boxY + 5, event.getColor());
    }

    private static void renderPinnedRecipe(DrawContext drawContext, MinecraftClient client) {
        String pinnedId = ClientOreCache.getPinnedPickaxeId();
        if (pinnedId == null) return;
        ModPickaxes.PickaxeRecipe recipe = ModPickaxes.getRecipe(pinnedId);
        if (recipe == null) return;

        int screenW = client.getWindow().getScaledWidth();
        int panelW = 155;
        int padding = 4;
        int lineH = 10;
        int x = screenW - panelW - 8;
        int y = 8;
        int panelH = padding + lineH + 4 + (recipe.ingredients().size() * lineH) + padding;

        drawContext.fill(x - padding, y - padding, x + panelW + padding, y + panelH - padding, COLOR_BG);
        drawContext.drawTextWithShadow(client.textRenderer, "§6★ Pinned: §e" + recipe.displayName(), x, y, 0xFFFFFFFF);
        y += lineH + 3;

        for (ModPickaxes.RecipeIngredient ing : recipe.ingredients()) {
            OreRegistry.OreDefinition def = OreRegistry.getById(ing.oreId());
            String name = def != null ? def.displayName() : ing.oreId();
            if (ing.variant() != OreVariant.NORMAL) {
                name = (ing.variant() == OreVariant.IONIZED ? "⚡" : "🌌") + name;
            }
            long owned = ClientOreCache.getCount(ing.oreId(), ing.variant());
            boolean ok = owned >= ing.amount();
            String progress = (ok ? "§a" : "§c") + owned + "/" + ing.amount();

            drawContext.drawTextWithShadow(client.textRenderer, (ok ? "§a" : "§f") + name, x, y, 0xFFFFFFFF);
            drawContext.drawTextWithShadow(client.textRenderer, progress,
                    x + panelW - client.textRenderer.getWidth(progress), y, 0xFFFFFFFF);
            y += lineH;
        }
    }
}