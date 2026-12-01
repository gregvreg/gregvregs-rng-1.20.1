package name.modid;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Polished REx-inspired HUD:
 * - Unified Top-Center Bar: 10-second bold-italic Exotic+ Spawn Message (temporarily replaces Event bar, never shows ore name)
 * - Left Mining Panel: gradient card, layer accent bar, depth progress bar, mine capacity bar, top ores
 * - Bottom-Center WAILA Target Block Pill: 3D block icon + name + variant + tier + rarity
 * - Top-Right Pinned Recipe Tracker: 3D pickaxe icon + live ingredient checklist
 */
public class HudOverlay {

    public static boolean visible = true;

    private static final int COLOR_BG_TOP    = 0xCC121022;
    private static final int COLOR_BG_BOTTOM = 0xCC090812;
    private static final int COLOR_BORDER    = 0xAA4D3E78;
    private static final int COLOR_SUB       = 0xFFB0AEC4;
    private static final NumberFormat NUM_FMT = NumberFormat.getIntegerInstance(Locale.US);

    public static void register() {
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            if (!visible) return;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null) return;

            // Unified Top-Center Bar (Spawn Message takes priority over Server Event for 10s, just like REx!)
            if (!renderSpawnMessageBar(drawContext, client, tickDelta)) {
                renderTopbarEvent(drawContext, client);
            }

            // WAILA-style Target Block HUD with 3D block icon
            renderTargetBlockInfo(drawContext, client);

            if (!ItemTeleport.isMiningDimension(client.player.getWorld())) return;

            renderMiningPanel(drawContext, client);
            renderPinnedRecipe(drawContext, client);
        });
    }

    /**
     * Renders the 10-second Top-Center Exotic+ Spawn Message Bar (bold + italic, no ore name/coords)
     * with smooth fade-in/fade-out and shrinking timer bar. Returns true if active.
     */
    private static boolean renderSpawnMessageBar(DrawContext drawContext, MinecraftClient client, float tickDelta) {
        ClientOreCache.SpawnBanner banner = ClientOreCache.getActiveBanner();
        if (banner == null || banner.remainingTicks <= 0) return false;

        float remaining = Math.max(0.0f, banner.remainingTicks - tickDelta);
        float elapsed = banner.totalTicks - remaining;

        // Smooth fade-in (first 8 ticks) and fade-out (last 16 ticks)
        float alpha = 1.0f;
        if (elapsed < 8.0f) {
            alpha = Math.max(0.05f, elapsed / 8.0f);
        } else if (remaining < 16.0f) {
            alpha = Math.max(0.05f, remaining / 16.0f);
        }

        int aBg = Math.round(alpha * 220);
        int aBorder = Math.round(alpha * 255);
        int aText = Math.max(12, Math.round(alpha * 255));

        int rgb = banner.color & 0x00FFFFFF;
        int borderColor = (aBorder << 24) | rgb;
        int textColor = (aText << 24) | rgb;
        int bgTop = (aBg << 24) | 0x161028;
        int bgBot = (aBg << 24) | 0x0A0814;

        String styledMsg = "§l§o" + banner.title;
        int screenW = client.getWindow().getScaledWidth();
        int msgW = client.textRenderer.getWidth(styledMsg);
        int boxW = Math.max(210, msgW + 28);
        int boxH = 24;
        int boxX = (screenW - boxW) / 2;
        int boxY = 8;

        drawContext.fillGradient(boxX, boxY, boxX + boxW, boxY + boxH, bgTop, bgBot);
        drawContext.drawBorder(boxX, boxY, boxW, boxH, borderColor);
        // Subtle top shimmer line
        drawContext.fill(boxX + 2, boxY + 1, boxX + boxW - 2, boxY + 2, ((aBorder / 3) << 24) | 0xFFFFFF);

        drawContext.drawTextWithShadow(client.textRenderer, styledMsg,
                boxX + (boxW - msgW) / 2, boxY + 6, textColor);

        // Smooth shrinking 10-second timer bar
        float progress = remaining / (float) banner.totalTicks;
        int barW = Math.max(1, Math.round((boxW - 4) * progress));
        drawContext.fill(boxX + 2, boxY + boxH - 3, boxX + 2 + barW, boxY + boxH - 1, borderColor);

        return true;
    }

    private static void renderTopbarEvent(DrawContext drawContext, MinecraftClient client) {
        ServerEventManager.ServerEventType event = ClientOreCache.getActiveEvent();
        if (event == ServerEventManager.ServerEventType.NONE) return;

        int secs = ClientOreCache.getEventRemainingSeconds();
        String timer = String.format("%02d:%02d", secs / 60, secs % 60);
        String text = "★ " + event.getDisplayName() + " — " + event.getBonusDescription() + "  [" + timer + "]";

        int screenW = client.getWindow().getScaledWidth();
        int textW = client.textRenderer.getWidth(text);
        int boxW = textW + 20;
        int boxH = 20;
        int boxX = (screenW - boxW) / 2;
        int boxY = 8;

        drawContext.fillGradient(boxX, boxY, boxX + boxW, boxY + boxH, 0xCC18142C, 0xCC0C0A18);
        drawContext.drawBorder(boxX, boxY, boxW, boxH, event.getColor());
        drawContext.drawTextWithShadow(client.textRenderer, text, boxX + 10, boxY + 6, event.getColor());
    }

    private static void renderMiningPanel(DrawContext drawContext, MinecraftClient client) {
        List<OreRegistry.OreDefinition> visibleOres = new ArrayList<>();
        for (OreRegistry.OreDefinition ore : OreRegistry.getAll()) {
            if (ClientOreCache.getTotalCount(ore.id()) > 0) {
                visibleOres.add(ore);
                if (visibleOres.size() >= 8) break;
            }
        }

        boolean inNatura = client.player.getWorld().getRegistryKey().equals(ItemTeleport.NATURA_KEY);
        int depth = MineLayer.depthFromY(client.player.getBlockY());
        String layerName;
        int layerColor;
        int layerMinDepth;
        int layerMaxDepth;
        if (inNatura) {
            NaturaLayer nl = NaturaLayer.atDepth(depth);
            layerName = nl.getDisplayName();
            layerColor = nl.getColor();
            layerMinDepth = nl.getMinDepth();
            layerMaxDepth = nl.getMaxDepth();
        } else {
            MineLayer ml = MineLayer.atDepth(depth);
            layerName = ml.getDisplayName();
            layerColor = ml.getColor();
            layerMinDepth = ml.getMinDepth();
            layerMaxDepth = ml.getMaxDepth();
        }
        long totalMined = ClientOreCache.getTotalMined();
        float mineRatio = ClientOreCache.getMineCapacityRatio();
        int minePercent = Math.round(mineRatio * 100.0f);

        int x = 8;
        int y = 8;
        int lineH = 11;
        int pad = 5;
        int panelW = 172;

        String offhandGear = LunaPlayerQoL.getActiveOffhandGearLabel(client.player);
        boolean anyGear = offhandGear != null;

        MiningMastery mastery = MiningMastery.forBlocks(totalMined);
        int luckSecs = ClientOreCache.getLuckBoostSeconds();
        boolean holdingPick = client.player.getMainHandStack().getItem() instanceof LunaPickaxe;
        int extraLuckH = (luckSecs > 0 ? lineH : 0) + (anyGear ? lineH : 0) + (holdingPick ? lineH : 0);
        int contentH = lineH * 4 + 12 + extraLuckH + (visibleOres.size() * lineH) + 12;
        int panelH = pad + contentH + pad;

        // Gradient card + border + colored left layer accent bar
        drawContext.fillGradient(x - pad, y - pad, x + panelW + pad, y + panelH - pad, COLOR_BG_TOP, COLOR_BG_BOTTOM);
        drawContext.drawBorder(x - pad, y - pad, panelW + pad * 2, panelH, COLOR_BORDER);
        drawContext.fill(x - pad, y - pad, x - pad + 2, y + panelH - pad, layerColor);

        // Header row
        String worldTitle = inNatura ? "§a§lWorld 1 • Natura" : "§b§lLuna Refuge";
        drawContext.drawTextWithShadow(client.textRenderer, worldTitle, x + 2, y, 0xFFFFFFFF);
        String resetStr = "§7Mine §f" + minePercent + "%";
        drawContext.drawTextWithShadow(client.textRenderer, resetStr,
                x + panelW - client.textRenderer.getWidth(resetStr), y, COLOR_SUB);
        y += lineH + 1;

        // Layer & Depth row
        String depthStr = depth + "m";
        drawContext.drawTextWithShadow(client.textRenderer, layerName, x + 2, y, layerColor);
        drawContext.drawTextWithShadow(client.textRenderer, "§7Depth: §f" + depthStr,
                x + panelW - client.textRenderer.getWidth("Depth: " + depthStr), y, COLOR_SUB);
        y += lineH;

        // Thin Layer Depth Progress Bar
        int layerSpan = Math.max(1, layerMaxDepth - layerMinDepth);
        float layerProg = Math.max(0.0f, Math.min(1.0f, (float) (depth - layerMinDepth) / layerSpan));
        drawContext.fill(x + 2, y, x + panelW, y + 2, 0x55FFFFFF);
        drawContext.fill(x + 2, y, x + 2 + Math.round((panelW - 2) * layerProg), y + 2, layerColor);
        y += 5;

        // Total Mined + Mastery Rank row
        drawContext.drawTextWithShadow(client.textRenderer, "§7Mined: §f" + NUM_FMT.format(totalMined), x + 2, y, COLOR_SUB);
        y += lineH;
        drawContext.drawTextWithShadow(client.textRenderer, mastery.colorCode + "★ " + mastery.title, x + 2, y, 0xFFFFFFFF);
        int bonusPct = Math.round((mastery.layerLuckMult - 1.0f) * 100f);
        String rankBonus = bonusPct > 0 ? "§e+" + bonusPct + "% Luck" : "§8Rank 0";
        drawContext.drawTextWithShadow(client.textRenderer, rankBonus,
                x + panelW - client.textRenderer.getWidth(rankBonus), y, 0xFFFFDD66);
        y += lineH;

        // Live Effective Layer Luck when holding a mod pickaxe
        if (client.player.getMainHandStack().getItem() instanceof LunaPickaxe heldPick) {
            float evMult = ClientOreCache.getActiveEvent().getLayerLuckMult();
            float elixMult = luckSecs > 0 ? 2.0f : 1.0f;
            float effLuck = heldPick.layerLuck * mastery.layerLuckMult
                    * LunaPlayerQoL.getGearLayerLuckBonus(client.player) * evMult * elixMult;
            String luckVal = effLuck >= 1000f
                    ? String.format("§d§lx%,.0f", effLuck)
                    : String.format("§bx%.2f", effLuck);
            drawContext.drawTextWithShadow(client.textRenderer, "§7Layer Luck:", x + 2, y, COLOR_SUB);
            drawContext.drawTextWithShadow(client.textRenderer, luckVal,
                    x + panelW - client.textRenderer.getWidth(luckVal), y, 0xFF66EEFF);
            y += lineH;
        }

        // Active Cosmic Luck Elixir timer
        if (luckSecs > 0) {
            String boostTimer = String.format("%02d:%02d", luckSecs / 60, luckSecs % 60);
            drawContext.drawTextWithShadow(client.textRenderer, "§d✦ Luck x2.0", x + 2, y, 0xFFFF66FF);
            drawContext.drawTextWithShadow(client.textRenderer, "§e" + boostTimer,
                    x + panelW - client.textRenderer.getWidth(boostTimer), y, 0xFFFFEE55);
            y += lineH;
        }

        // Active Offhand Passive Gear (Left Hand Only)
        if (anyGear) {
            drawContext.drawTextWithShadow(client.textRenderer, offhandGear, x + 2, y, 0xFFFFFFFF);
            y += lineH;
        }

        drawContext.fill(x + 2, y, x + panelW, y + 1, 0x44FFFFFF);
        y += 4;

        // Top collected ores
        for (OreRegistry.OreDefinition ore : visibleOres) {
            long total = ClientOreCache.getTotalCount(ore.id());
            long ion = ClientOreCache.getCount(ore.id(), OreVariant.IONIZED);
            long spc = ClientOreCache.getCount(ore.id(), OreVariant.SPECTRAL);

            String suffix = (spc > 0 ? " §d🌌" : "") + (ion > 0 ? " §b⚡" : "");
            drawContext.drawTextWithShadow(client.textRenderer, ore.displayName() + suffix, x + 2, y, ore.hudColor());

            String countStr = NUM_FMT.format(total);
            drawContext.drawTextWithShadow(client.textRenderer, countStr,
                    x + panelW - client.textRenderer.getWidth(countStr), y, ore.hudColor());
            y += lineH;
        }

        drawContext.drawTextWithShadow(client.textRenderer, "§8[G] Menu [P] Portal [K] Guide [H] HUD", x + 2, y + 2, 0xFF777777);
    }

    /**
     * Polished WAILA-style Target Block HUD with 3D Block ItemStack icon, variant, tier, and rarity.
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
            nameColor = 0xFFAAAAAA;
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
        int textW = Math.max(w1, w2);
        int iconArea = 22;
        int boxW = iconArea + textW + 14;
        int boxH = 26;
        int boxX = (screenW - boxW) / 2;
        int boxY = screenH - 66;

        drawContext.fillGradient(boxX, boxY, boxX + boxW, boxY + boxH, COLOR_BG_TOP, COLOR_BG_BOTTOM);
        drawContext.drawBorder(boxX, boxY, boxW, boxH, (nameColor & 0x00FFFFFF) | 0xAA000000);

        // 3D block icon on the left
        ItemStack iconStack = new ItemStack(state.getBlock());
        if (!iconStack.isEmpty()) {
            drawContext.drawItem(iconStack, boxX + 5, boxY + 5);
        }

        drawContext.drawTextWithShadow(client.textRenderer, nameLine, boxX + iconArea + 4, boxY + 4, nameColor);
        drawContext.drawTextWithShadow(client.textRenderer, metaLine, boxX + iconArea + 4, boxY + 14, 0xFFAAAAAA);
    }

    private static void renderPinnedRecipe(DrawContext drawContext, MinecraftClient client) {
        String pinnedId = ClientOreCache.getPinnedPickaxeId();
        if (pinnedId == null) return;
        ModPickaxes.PickaxeRecipe recipe = ModPickaxes.getRecipe(pinnedId);
        if (recipe == null) return;

        int screenW = client.getWindow().getScaledWidth();
        int panelW = 166;
        int pad = 5;
        int lineH = 11;
        int x = screenW - panelW - 8;
        int y = 8;
        int panelH = pad + 18 + 4 + (recipe.ingredients().size() * lineH) + pad;

        drawContext.fillGradient(x - pad, y - pad, x + panelW + pad, y + panelH - pad, COLOR_BG_TOP, COLOR_BG_BOTTOM);
        drawContext.drawBorder(x - pad, y - pad, panelW + pad * 2, panelH, 0xAAFFAA33);
        drawContext.fill(x - pad, y - pad, x - pad + 2, y + panelH - pad, 0xFFFFAA33);

        drawContext.drawItem(new ItemStack(recipe.pickaxe()), x + 1, y - 1);
        drawContext.drawTextWithShadow(client.textRenderer, "§6Pinned Recipe", x + 20, y, 0xFFFFAA33);
        drawContext.drawTextWithShadow(client.textRenderer, "§e" + recipe.displayName(), x + 20, y + 9, 0xFFFFFFFF);
        y += 20;

        drawContext.fill(x + 2, y, x + panelW, y + 1, 0x44FFFFFF);
        y += 3;

        for (ModPickaxes.RecipeIngredient ing : recipe.ingredients()) {
            OreRegistry.OreDefinition def = OreRegistry.getById(ing.oreId());
            String name = def != null ? def.displayName() : ing.oreId();
            if (ing.variant() != OreVariant.NORMAL) {
                name = (ing.variant() == OreVariant.IONIZED ? "⚡" : "🌌") + name;
            }
            long owned = ClientOreCache.getCount(ing.oreId(), ing.variant());
            boolean ok = owned >= ing.amount();
            String progress = (ok ? "§a" : "§c") + NUM_FMT.format(owned) + "/" + NUM_FMT.format(ing.amount());

            drawContext.drawTextWithShadow(client.textRenderer, (ok ? "§a✔ " : "§7• ") + name, x + 2, y, 0xFFFFFFFF);
            drawContext.drawTextWithShadow(client.textRenderer, progress,
                    x + panelW - client.textRenderer.getWidth(progress), y, 0xFFFFFFFF);
            y += lineH;
        }
    }
}