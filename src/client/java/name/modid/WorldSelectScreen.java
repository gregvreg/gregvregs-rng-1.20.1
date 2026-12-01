package name.modid;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/**
 * Big REx-style World Selection HUD opened by right-clicking the REx Portal item.
 */
public class WorldSelectScreen extends Screen {

    private static final int PANEL_W = 424;
    private static final int PANEL_H = 252;

    public WorldSelectScreen() {
        super(Text.literal("REx Portal — World Selection"));
    }

    @Override
    protected void init() {
        clearChildren();
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;

        // Playable World 1: Natura (top-left card)
        addDrawableChild(ButtonWidget.builder(Text.literal("§a▶ Enter World 1: Natura"), btn -> {
            ClientOreCache.sendTeleportWorldRequest("natura");
            close();
        }).dimensions(left + 16, top + 114, 188, 20).build());

        // Playable Subworld 1: Luna Refuge (top-right card)
        addDrawableChild(ButtonWidget.builder(Text.literal("§b▶ Enter Subworld 1: Luna Refuge"), btn -> {
            ClientOreCache.sendTeleportWorldRequest("luna_refuge");
            close();
        }).dimensions(left + 220, top + 114, 188, 20).build());

        // Coming Soon placeholders (disabled buttons)
        ButtonWidget caverna = addDrawableChild(ButtonWidget.builder(Text.literal("§8Locked (Coming Soon)"), btn -> {})
                .dimensions(left + 16, top + 194, 122, 16).build());
        caverna.active = false;

        ButtonWidget digita = addDrawableChild(ButtonWidget.builder(Text.literal("§8Locked (Coming Soon)"), btn -> {})
                .dimensions(left + 151, top + 194, 122, 16).build());
        digita.active = false;

        ButtonWidget farlight = addDrawableChild(ButtonWidget.builder(Text.literal("§8Locked (Coming Soon)"), btn -> {})
                .dimensions(left + 286, top + 194, 122, 16).build());
        farlight.active = false;

        // Bottom bar: Overworld + Close
        addDrawableChild(ButtonWidget.builder(Text.literal("§f↩ Return to Overworld"), btn -> {
            ClientOreCache.sendTeleportWorldRequest("overworld");
            close();
        }).dimensions(left + 14, top + PANEL_H - 28, 170, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), btn -> close())
                .dimensions(left + PANEL_W - 74, top + PANEL_H - 28, 60, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;

        // Main outer cosmic frame
        context.fillGradient(left, top, left + PANEL_W, top + PANEL_H, 0xEE131028, 0xEE070612);
        context.fillGradient(left + 1, top + 1, left + PANEL_W - 1, top + 26, 0xDD2A1E54, 0xDD140E2C);
        context.drawBorder(left, top, PANEL_W, PANEL_H, 0xFF7B62C4);

        context.drawTextWithShadow(textRenderer, "§d§l✦ REx Portal §7• §fWorld & Subworld Selector", left + 12, top + 9, 0xFFFFFFFF);
        String current = getCurrentDimensionLabel();
        context.drawTextWithShadow(textRenderer, current, left + PANEL_W - textRenderer.getWidth(current) - 12, top + 9, 0xFFFFFFFF);

        // === CARD 1: WORLD 1 • NATURA ===
        int c1x = left + 12, c1y = top + 34, cW = 196, cH = 106;
        context.fillGradient(c1x, c1y, c1x + cW, c1y + cH, 0xCC112A1B, 0xCC07140D);
        context.drawBorder(c1x, c1y, cW, cH, 0xFF3CE07A);
        context.fill(c1x, c1y, c1x + cW, c1y + 3, 0xFF3CE07A);
        context.drawItem(new ItemStack(Items.OAK_SAPLING), c1x + 8, c1y + 10);
        context.drawTextWithShadow(textRenderer, "§a§lWORLD 1 • NATURA", c1x + 28, c1y + 10, 0xFF55FF99);
        context.drawTextWithShadow(textRenderer, "§7The Great World Tree", c1x + 28, c1y + 21, 0xFFAAAAAA);
        context.drawTextWithShadow(textRenderer, "§f• 9 Layers: §aStone §7→ §cInner Core", c1x + 8, c1y + 38, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "§f• Depth: §e573m §7| §fMine under the Tree!", c1x + 8, c1y + 50, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "§f• Signature Ores: §dWorld Tree Heart§7, §bTerranova", c1x + 8, c1y + 62, 0xFFFFFFFF);

        // === CARD 2: SUBWORLD 1 • LUNA REFUGE ===
        int c2x = left + 216, c2y = top + 34;
        context.fillGradient(c2x, c2y, c2x + cW, c2y + cH, 0xCC161836, 0xCC0A0B1C);
        context.drawBorder(c2x, c2y, cW, cH, 0xFF64B5FF);
        context.fill(c2x, c2y, c2x + cW, c2y + 3, 0xFF64B5FF);
        context.drawItem(new ItemStack(ModBlocks.MOON_STONE), c2x + 8, c2y + 10);
        context.drawTextWithShadow(textRenderer, "§b§lSUBWORLD 1 • LUNA REFUGE", c2x + 28, c2y + 10, 0xFF66CCFF);
        context.drawTextWithShadow(textRenderer, "§7Lunar Mining Outpost", c2x + 28, c2y + 21, 0xFFAAAAAA);
        context.drawTextWithShadow(textRenderer, "§f• 4 Layers: §7Moon Stone §7→ §5Rocc", c2x + 8, c2y + 38, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "§f• Depth: §e573m §7| §d4 Themed Caves", c2x + 8, c2y + 50, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "§f• Signature Ores: §bInfinictrite§7, §aZenith Core", c2x + 8, c2y + 62, 0xFFFFFFFF);

        // === UPCOMING WORLDS ROW ===
        drawUpcomingCard(context, left + 12, top + 148, 130, 68, "§9WORLD 2 • CAVERNA", "Slate → Void", 0xFF4466AA);
        drawUpcomingCard(context, left + 147, top + 148, 130, 68, "§2WORLD 0 • DIGITA", "Steel → Twilement", 0xFF33AA77);
        drawUpcomingCard(context, left + 282, top + 148, 130, 68, "§5SUBWORLD 2 • FARLIGHT", "Space Rock → ???", 0xFF8855CC);

        super.render(context, mouseX, mouseY, delta);
    }

    private void drawUpcomingCard(DrawContext ctx, int x, int y, int w, int h, String title, String sub, int borderCol) {
        ctx.fillGradient(x, y, x + w, y + h, 0x9912111D, 0x990A0912);
        ctx.drawBorder(x, y, w, h, (borderCol & 0x00FFFFFF) | 0x66000000);
        ctx.drawTextWithShadow(textRenderer, title, x + 6, y + 8, 0xFFCCCCCC);
        ctx.drawTextWithShadow(textRenderer, "§7" + sub, x + 6, y + 21, 0xFF888888);
        ctx.drawTextWithShadow(textRenderer, "§8In Development", x + 6, y + 33, 0xFF666666);
    }

    private String getCurrentDimensionLabel() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return "";
        var key = client.world.getRegistryKey();
        if (key.equals(ItemTeleport.NATURA_KEY)) return "§7Current: §aWorld 1 • Natura";
        if (key.equals(ItemTeleport.LUNA_REFUGE_KEY)) return "§7Current: §bSubworld 1 • Luna Refuge";
        return "§7Current: §fOverworld";
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
