package name.modid;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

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
            if (client.player == null || client.world == null) return;

            // Always show the 10-second Spawn Banner if active (even right after crafting)
            int topOffset = renderTopbarEvent(drawContext, client);
            renderSpawnBanner(drawContext, client, topOffset);

            // Looked-at block display works anywhere for RNG blocks & inside Luna Refuge
            renderTargetBlockInfo(drawContext, client);

            boolean inLuna = client.player.getWorld().getRegistryKey()
                    .equals(ItemTeleport.LUNA_REFUGE_KEY);
            if (!inLuna) return;

            renderMiningPanel(drawContext, client);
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

        String depthPrefix = "Depth: " + depth + "m  |  ";
        drawContext.drawTextWithShadow(client.textRenderer, depthPrefix, x, y, COLOR_SUB);
        int prefixW = client.textRenderer.getWidth(depthPrefix);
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

    /**
     * Renders the active Topbar Server Event banner at top-center and returns the Y coordinate below it.
     */
    private static int renderTopbarEvent(DrawContext drawContext, MinecraftClient client) {
        ServerEventManager.ServerEventType event = ClientOreCache.getActiveEvent();
        if (event == ServerEventManager.ServerEventType.NONE) return 6;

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
        return boxY + 22;
    }

    /**
     * Renders the 10-second Top-Center Spawn Announcement Bar (with shrinking progress bar)
     * instead of spamming rare ore/cave spawn messages in chat.
     */
    private static void renderSpawnBanner(DrawContext drawContext, MinecraftClient client, int topY) {
        ClientOreCache.SpawnBanner banner = ClientOreCache.getActiveBanner();
        if (banner == null || banner.remainingTicks <= 0) return;

        int screenW = client.getWindow().getScaledWidth();
        int titleW = client.textRenderer.getWidth(banner.title);
        int subW = client.textRenderer.getWidth(banner.subtitle);
        int boxW = Math.max(180, Math.max(titleW, subW) + 24);
        int boxH = 30;
        int boxX = (screenW - boxW) / 2;

        // Background + colored border
        drawContext.fill(boxX, topY, boxX + boxW, topY + boxH, 0xDD0D0B1A);
        drawContext.drawBorder(boxX, topY, boxW, boxH, banner.color);

        // Centered title & subtitle
        drawContext.drawTextWithShadow(client.textRenderer, banner.title,
                boxX + (boxW - titleW) / 2, topY + 5, banner.color);
        drawContext.drawTextWithShadow(client.textRenderer, banner.subtitle,
                boxX + (boxW - subW) / 2, topY + 16, 0xFFE0E0E0);

        // Shrinking 10-second countdown bar at the bottom of the banner
        float progress = (float) banner.remainingTicks / (float) banner.totalTicks;
        int barW = Math.max(1, Math.round((boxW - 2) * progress));
        drawContext.fill(boxX + 1, topY + boxH - 3, boxX + 1 + barW, topY + boxH - 1, banner.color);
    }

    /**
     * WAILA-style target block info pill showing the name, variant, tier, and rarity of the block being looked at.
     */
    private static void renderTargetBlockInfo(DrawContext drawContext, MinecraftClient client) {
        HitResult hit = client.crosshairTarget;
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) return;

        BlockState state = client.world.getBlockState(blockHit.getBlockPos());
        if (state.isAir()) return;

        String nameLine;
        String metaLine;
        int nameColor;

        OreRegistry.OreDefinition def = OreRegistry.getByBlock(state.getBlock());
        if (def != null) {
            OreVariant variant = RngOreBlock.getVariant(state);
            String varPrefix = variant == OreVariant.NORMAL
                    ? ""
                    : (variant == OreVariant.IONIZED ? "§b⚡ Ionized " : "§d🌌 Spectral ");
            nameLine = varPrefix + def.displayName();
            nameColor = variant == OreVariant.SPECTRAL
                    ? 0xFFFF55FF
                    : (variant == OreVariant.IONIZED ? 0xFF55FFFF : def.hudColor());

            if (def.caveBaseBlock()) {
                metaLine = "§7Cave Wall Block";
            } else if (def.tier() == OreTier.LAYER) {
                metaLine = "§7Layer Block";
            } else {
                String rarity = "1/" + NUM_FMT.format((long) def.baseRarity());
                String tag = def.isCaveExclusive() ? " §d• Cave Exclusive" : "";
                metaLine = "§7" + def.tier().getDisplayName() + " • " + rarity + tag;
            }
        } else if (state.isOf(ModBlocks.UNREVEALED_ROCK)) {
            nameLine = "Unrevealed Rock";
            metaLine = "§7Mine to reveal";
            nameColor = 0xFF999999;
        } else {
            boolean inLuna = client.player.getWorld().getRegistryKey().equals(ItemTeleport.LUNA_REFUGE_KEY);
            if (!inLuna) return;
            nameLine = state.getBlock().getName().getString();
            metaLine = "§7Block";
            nameColor = 0xFFCCCCCC;
        }

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        int w1 = client.textRenderer.getWidth(nameLine);
        int w2 = client.textRenderer.getWidth(metaLine);
        int boxW = Math.max(w1, w2) + 16;
        int boxH = 26;
        int boxX = (screenW - boxW) / 2;
        int boxY = screenH - 64;

        drawContext.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0xCC0C0C16);
        drawContext.drawBorder(boxX, boxY, boxW, boxH, (nameColor & 0x00FFFFFF) | 0x88000000);
        drawContext.drawTextWithShadow(client.textRenderer, nameLine, boxX + (boxW - w1) / 2, boxY + 4, nameColor);
        drawContext.drawTextWithShadow(client.textRenderer, metaLine, boxX + (boxW - w2) / 2, boxY + 14, 0xFFAAAAAA);
    }

    private static void renderPinnedRecipe(DrawContext drawContext, MinecraftClient client) {
        String pinnedId = ClientOreCache.getPinnedPickaxeId();
        if (pinnedId == null) return;
        ModPickaxes.PickaxeRecipe recipe = ModPickaxes.getRecipe(pinnedId);
        if (recipe == null) return;

        int screenW = client.getWindow().getScaledWidth();
        int panelW = 160;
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