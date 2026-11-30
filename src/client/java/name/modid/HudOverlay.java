package name.modid;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public class HudOverlay {

    public static boolean visible = true;

    private static final int COLOR_TITLE = 0xFFFFFFFF;
    private static final int COLOR_SUB   = 0xFFAAAAAA;
    private static final int COLOR_BG    = 0xAA000000;

    public static void register() {
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            if (!visible) return;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) return;

            if (!client.player.getWorld().getRegistryKey()
                    .equals(ItemTeleport.LUNA_REFUGE_KEY)) return;

            List<OreRegistry.OreDefinition> visibleOres = new ArrayList<>();
            for (OreRegistry.OreDefinition ore : OreRegistry.getAll()) {
                if (ClientOreCache.getCount(ore.id()) > 0) {
                    visibleOres.add(ore);
                }
            }

            int depth = Math.max(0, RngMiningListener.SURFACE_Y - client.player.getBlockY());
            long totalMined = ClientOreCache.getTotalMined();

            int x = 8;
            int y = 8;
            int lineH = 11;
            int padding = 4;
            int panelW = 155;

            // Title + Depth/Mined subtitle + divider + ore lines
            int contentH = lineH + lineH + 5 + (visibleOres.size() * lineH);
            int panelH = padding + contentH + padding;

            drawContext.fill(x - padding, y - padding,
                    x + panelW + padding, y + panelH - padding, COLOR_BG);

            drawContext.drawTextWithShadow(client.textRenderer,
                    "§f§lGregvregs RNG", x, y, COLOR_TITLE);
            y += lineH;

            drawContext.drawTextWithShadow(client.textRenderer,
                    "Depth: " + depth + "m  |  Mined: " + totalMined, x, y, COLOR_SUB);
            y += lineH + 1;

            drawContext.fill(x - padding, y, x + panelW + padding, y + 1, 0x55FFFFFF);
            y += 4;

            for (OreRegistry.OreDefinition ore : visibleOres) {
                long count = ClientOreCache.getCount(ore.id());
                drawContext.drawTextWithShadow(client.textRenderer, ore.displayName(), x, y, ore.hudColor());

                String countStr = String.valueOf(count);
                int textW = client.textRenderer.getWidth(countStr);
                drawContext.drawTextWithShadow(client.textRenderer,
                        countStr, x + panelW - textW, y, ore.hudColor());

                y += lineH;
            }
        });
    }
}