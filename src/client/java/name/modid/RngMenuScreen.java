package name.modid;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Main Gregvregs RNG menu (opened with [G]):
 * - Tab 0: Ore Encyclopedia (filter by All / Normal / Ionized / Spectral, scrollable)
 * - Tab 1: Pickaxe Forge (list-based crafting from virtual ore inventory + Pin Recipe)
 */
public class RngMenuScreen extends Screen {

    private static final int PANEL_W = 360;
    private static final int PANEL_H = 225;
    private static final NumberFormat NUM_FMT = NumberFormat.getIntegerInstance(Locale.US);

    private int activeTab = 0; // 0 = Ores, 1 = Forge
    private int variantFilter = 0; // 0 = All, 1 = Normal, 2 = Ionized, 3 = Spectral
    private int oreScroll = 0;
    private int selectedRecipeIdx = 1; // Default to Nostalgic Axe in Forge

    private final List<ModPickaxes.PickaxeRecipe> recipes = new ArrayList<>();
    private ButtonWidget craftButton;
    private ButtonWidget pinButton;

    public RngMenuScreen() {
        super(Text.literal("Gregvregs RNG"));
    }

    @Override
    protected void init() {
        recipes.clear();
        recipes.addAll(ModPickaxes.getAllRecipes());
        if (selectedRecipeIdx >= recipes.size()) {
            selectedRecipeIdx = 0;
        }
        rebuildWidgets();
    }

    private void rebuildWidgets() {
        clearChildren();
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;

        // Top tab buttons
        addDrawableChild(ButtonWidget.builder(Text.literal(activeTab == 0 ? "§e▶ Ore Encyclopedia" : "Ore Encyclopedia"), btn -> {
            activeTab = 0;
            oreScroll = 0;
            rebuildWidgets();
        }).dimensions(left + 8, top + 24, 118, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal(activeTab == 1 ? "§e▶ Pickaxe Forge" : "Pickaxe Forge"), btn -> {
            activeTab = 1;
            rebuildWidgets();
        }).dimensions(left + 130, top + 24, 118, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), btn -> close())
                .dimensions(left + PANEL_W - 56, top + 24, 48, 18).build());

        if (activeTab == 0) {
            // Variant filter buttons
            String[] labels = {"All", "Normal", "⚡ Ionized", "🌌 Spectral"};
            for (int i = 0; i < labels.length; i++) {
                final int idx = i;
                String text = (variantFilter == idx ? "§b" : "§7") + labels[i];
                addDrawableChild(ButtonWidget.builder(Text.literal(text), btn -> {
                    variantFilter = idx;
                    oreScroll = 0;
                    rebuildWidgets();
                }).dimensions(left + 8 + i * 86, top + 46, 82, 16).build());
            }
        } else {
            // Pickaxe selector buttons on left column (all 8 tiers fit cleanly)
            for (int i = 0; i < recipes.size(); i++) {
                final int idx = i;
                ModPickaxes.PickaxeRecipe recipe = recipes.get(i);
                String prefix = (idx == selectedRecipeIdx) ? "§e▶ " : "";
                addDrawableChild(ButtonWidget.builder(Text.literal(prefix + recipe.displayName()), btn -> {
                    selectedRecipeIdx = idx;
                    rebuildWidgets();
                }).dimensions(left + 8, top + 46 + i * 21, 132, 19).build());
            }

            ModPickaxes.PickaxeRecipe selected = recipes.get(selectedRecipeIdx);
            boolean canCraft = ClientOreCache.canCraft(selected);
            craftButton = addDrawableChild(ButtonWidget.builder(Text.literal(canCraft ? "§aCraft Pickaxe" : "§7Missing Ores"), btn -> {
                if (ClientOreCache.canCraft(selected)) {
                    ClientOreCache.sendCraftRequest(selected.pickaxeId());
                }
            }).dimensions(left + 150, top + PANEL_H - 28, 108, 20).build());
            craftButton.active = canCraft;

            boolean isPinned = selected.pickaxeId().equals(ClientOreCache.getPinnedPickaxeId());
            pinButton = addDrawableChild(ButtonWidget.builder(Text.literal(isPinned ? "§6Unpin Recipe" : "§ePin to HUD"), btn -> {
                if (isPinned) {
                    ClientOreCache.setPinnedPickaxeId(null);
                } else {
                    ClientOreCache.setPinnedPickaxeId(selected.pickaxeId());
                }
                rebuildWidgets();
            }).dimensions(left + 264, top + PANEL_H - 28, 88, 20).build());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (activeTab == 1 && craftButton != null && !recipes.isEmpty()) {
            ModPickaxes.PickaxeRecipe selected = recipes.get(selectedRecipeIdx);
            boolean canCraft = ClientOreCache.canCraft(selected);
            craftButton.active = canCraft;
            craftButton.setMessage(Text.literal(canCraft ? "§aCraft Pickaxe" : "§7Missing Ores"));
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (activeTab == 0) {
            int maxScroll = Math.max(0, getFilteredOres().size() - 10);
            oreScroll = Math.max(0, Math.min(maxScroll, oreScroll - (int) Math.signum(amount)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    private List<OreRegistry.OreDefinition> getFilteredOres() {
        List<OreRegistry.OreDefinition> list = new ArrayList<>();
        for (OreRegistry.OreDefinition ore : OreRegistry.getAll()) {
            boolean include = switch (variantFilter) {
                case 1 -> ClientOreCache.getCount(ore.id(), OreVariant.NORMAL) > 0;
                case 2 -> ClientOreCache.getCount(ore.id(), OreVariant.IONIZED) > 0;
                case 3 -> ClientOreCache.getCount(ore.id(), OreVariant.SPECTRAL) > 0;
                default -> true;
            };
            if (include) list.add(ore);
        }
        return list;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);

        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;

        // Main panel background & border
        context.fill(left, top, left + PANEL_W, top + PANEL_H, 0xE610101C);
        context.drawBorder(left, top, PANEL_W, PANEL_H, 0xFF5A4A8A);

        // Header
        context.drawTextWithShadow(textRenderer, "§f§lGregvregs RNG §7— Virtual Ore Inventory & Forge", left + 10, top + 8, 0xFFFFFFFF);
        String minedStr = "§7Mined: §f" + NUM_FMT.format(ClientOreCache.getTotalMined());
        context.drawTextWithShadow(textRenderer, minedStr, left + PANEL_W - textRenderer.getWidth(minedStr) - 10, top + 8, 0xFFFFFFFF);

        if (activeTab == 0) {
            renderOreEncyclopedia(context, left, top);
        } else {
            renderPickaxeForge(context, left, top);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private void renderOreEncyclopedia(DrawContext context, int left, int top) {
        int listTop = top + 68;
        context.fill(left + 8, listTop, left + PANEL_W - 8, top + PANEL_H - 10, 0xAA080810);

        // Column headers
        context.drawTextWithShadow(textRenderer, "§7Ore", left + 14, listTop + 4, 0xFFAAAAAA);
        context.drawTextWithShadow(textRenderer, "§7Tier / Rarity", left + 122, listTop + 4, 0xFFAAAAAA);
        context.drawTextWithShadow(textRenderer, "§fNorm", left + 232, listTop + 4, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "§b⚡Ion", left + 275, listTop + 4, 0xFF55FFFF);
        context.drawTextWithShadow(textRenderer, "§d🌌Spc", left + 314, listTop + 4, 0xFFFF55FF);
        context.fill(left + 10, listTop + 15, left + PANEL_W - 10, listTop + 16, 0x55FFFFFF);

        List<OreRegistry.OreDefinition> ores = getFilteredOres();
        int visibleRows = 10;
        int y = listTop + 20;

        if (ores.isEmpty()) {
            context.drawTextWithShadow(textRenderer, "§7No ores discovered for this filter yet.", left + 16, y + 6, 0xFF888888);
            return;
        }

        for (int i = oreScroll; i < Math.min(ores.size(), oreScroll + visibleRows); i++) {
            OreRegistry.OreDefinition ore = ores.get(i);
            long norm = ClientOreCache.getCount(ore.id(), OreVariant.NORMAL);
            long ion = ClientOreCache.getCount(ore.id(), OreVariant.IONIZED);
            long spc = ClientOreCache.getCount(ore.id(), OreVariant.SPECTRAL);
            boolean discovered = (norm + ion + spc) > 0;

            String name = discovered ? ore.displayName() : "§8??? (" + ore.tier().getDisplayName() + ")";
            int nameColor = discovered ? ore.hudColor() : 0xFF666666;
            context.drawTextWithShadow(textRenderer, name, left + 14, y, nameColor);

            String rarityText = ore.tier() == OreTier.LAYER
                    ? "Layer"
                    : "1/" + NUM_FMT.format((long) ore.baseRarity()) + (ore.isCaveExclusive() ? " §d[Cave]" : "");
            context.drawTextWithShadow(textRenderer, rarityText, left + 122, y, ore.tier().getColor());

            context.drawTextWithShadow(textRenderer, NUM_FMT.format(norm), left + 232, y, norm > 0 ? 0xFFFFFFFF : 0xFF555555);
            context.drawTextWithShadow(textRenderer, NUM_FMT.format(ion), left + 275, y, ion > 0 ? 0xFF55FFFF : 0xFF555555);
            context.drawTextWithShadow(textRenderer, NUM_FMT.format(spc), left + 314, y, spc > 0 ? 0xFFFF55FF : 0xFF555555);

            y += 12;
        }
    }

    private void renderPickaxeForge(DrawContext context, int left, int top) {
        if (recipes.isEmpty()) return;
        ModPickaxes.PickaxeRecipe recipe = recipes.get(selectedRecipeIdx);
        LunaPickaxe pick = recipe.pickaxe();

        int boxX = left + 148;
        int boxY = top + 50;
        int boxW = PANEL_W - 156;
        int boxH = PANEL_H - 84;
        context.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0xAA080810);

        int x = boxX + 8;
        int y = boxY + 6;
        context.drawTextWithShadow(textRenderer, "§e§l" + recipe.displayName() + " §7(Tier " + pick.tier + ")", x, y, 0xFFFFFFFF);
        y += 13;
        context.drawTextWithShadow(textRenderer, String.format("§bLayer Luck: x%.1f  §dCave Ore: x%.1f", pick.layerLuck, pick.caveOreLuck), x, y, 0xFFFFFFFF);
        y += 11;
        context.drawTextWithShadow(textRenderer, String.format("§dCave Type: x%.1f", pick.caveTypeLuck), x, y, 0xFFFFFFFF);
        y += 11;
        String ability = pick.explosionType > 0
                ? pick.abilityDescription + " (1/" + Math.round(1.0f / pick.procRate) + ")"
                : "None";
        context.drawTextWithShadow(textRenderer, "§6Ability: §f" + ability, x, y, 0xFFFFFFFF);
        y += 14;

        context.fill(boxX + 6, y, boxX + boxW - 6, y + 1, 0x55FFFFFF);
        y += 5;
        context.drawTextWithShadow(textRenderer, "§7Required Ores:", x, y, 0xFFAAAAAA);
        y += 12;

        for (ModPickaxes.RecipeIngredient ing : recipe.ingredients()) {
            OreRegistry.OreDefinition def = OreRegistry.getById(ing.oreId());
            String oreName = def != null ? def.displayName() : ing.oreId();
            if (ing.variant() != OreVariant.NORMAL) {
                oreName = (ing.variant() == OreVariant.IONIZED ? "⚡ " : "🌌 ") + oreName;
            }
            long owned = ClientOreCache.getCount(ing.oreId(), ing.variant());
            boolean ok = owned >= ing.amount();
            String status = (ok ? "§a✔ " : "§c✘ ") + oreName;
            String progress = (ok ? "§a" : "§c") + NUM_FMT.format(owned) + " / " + NUM_FMT.format(ing.amount());

            context.drawTextWithShadow(textRenderer, status, x, y, 0xFFFFFFFF);
            context.drawTextWithShadow(textRenderer, progress, boxX + boxW - textRenderer.getWidth(progress) - 8, y, 0xFFFFFFFF);
            y += 11;
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
