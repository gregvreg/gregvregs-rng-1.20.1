package name.modid;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Polished Gregvregs RNG Menu (opened with [G]):
 * - Tab 0: Ore Encyclopedia with 3D block icons, variant filters, alternating rows & scrollbar
 * - Tab 1: Pickaxe Forge with 3D pickaxe & ore icons, live ingredient status, Craft & Pin Recipe
 */
public class RngMenuScreen extends Screen {

    private static final int PANEL_W = 392;
    private static final int PANEL_H = 240;
    private static final int VISIBLE_ORE_ROWS = 7;
    private static final int VISIBLE_PICK_ROWS = 8;
    private static final int VISIBLE_ITEM_ROWS = 7;
    private static final NumberFormat NUM_FMT = NumberFormat.getIntegerInstance(Locale.US);

    private int activeTab = 0; // 0 = Ores, 1 = Pickaxes, 2 = Items & Gears
    private int variantFilter = 0; // 0 = All, 1 = Normal, 2 = Ionized, 3 = Spectral
    private int oreScroll = 0;
    private int pickScroll = 0;
    private int itemScroll = 0;
    private int selectedRecipeIdx = 1;
    private int selectedItemIdx = 0;
    private String selectedOreId = null;

    private final List<ModPickaxes.PickaxeRecipe> recipes = new ArrayList<>();
    private final List<ModItems.CraftableItemRecipe> itemRecipes = new ArrayList<>();
    private ButtonWidget craftButton;
    private ButtonWidget craftFiveButton;
    private ButtonWidget withdrawNormalBtn;
    private ButtonWidget withdrawIonizedBtn;
    private ButtonWidget withdrawSpectralBtn;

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
        itemRecipes.clear();
        itemRecipes.addAll(ModItems.getAllCraftableRecipes());
        if (selectedItemIdx >= itemRecipes.size()) {
            selectedItemIdx = 0;
        }
        rebuildWidgets();
    }

    private void rebuildWidgets() {
        clearChildren();
        craftButton = null;
        craftFiveButton = null;
        withdrawNormalBtn = null;
        withdrawIonizedBtn = null;
        withdrawSpectralBtn = null;
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;

        // Top tab buttons
        addDrawableChild(ButtonWidget.builder(
                Text.literal(activeTab == 0 ? "§e▶ Encyclopedia" : "Encyclopedia"), btn -> {
                    activeTab = 0;
                    oreScroll = 0;
                    rebuildWidgets();
                }).dimensions(left + 10, top + 26, 94, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(activeTab == 1 ? "§e▶ Pickaxes" : "Pickaxes"), btn -> {
                    activeTab = 1;
                    rebuildWidgets();
                }).dimensions(left + 108, top + 26, 76, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal(activeTab == 2 ? "§e▶ Items & Gears" : "Items & Gears"), btn -> {
                    activeTab = 2;
                    rebuildWidgets();
                }).dimensions(left + 188, top + 26, 92, 18).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("§6📖 Guide"), btn -> {
                    if (client != null) client.setScreen(new GuidebookScreen());
                }).dimensions(left + 284, top + 26, 54, 18).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), btn -> close())
                .dimensions(left + PANEL_W - 50, top + 26, 40, 18).build());

        if (activeTab == 0) {
            String[] labels = {"All", "Normal", "⚡ Ionized", "🌌 Spectral"};
            for (int i = 0; i < labels.length; i++) {
                final int idx = i;
                String text = (variantFilter == idx ? "§b" : "§7") + labels[i];
                addDrawableChild(ButtonWidget.builder(Text.literal(text), btn -> {
                    variantFilter = idx;
                    oreScroll = 0;
                    rebuildWidgets();
                }).dimensions(left + 10 + i * 94, top + 49, 90, 16).build());
            }

            // Ore Placer: Withdraw Normal, Ionized, or Spectral placeable Trophy Block!
            int btnW = (PANEL_W - 28) / 3;
            withdrawNormalBtn = addDrawableChild(ButtonWidget.builder(
                    Text.literal(getWithdrawLabel(OreVariant.NORMAL)), btn -> {
                        if (selectedOreId != null && ClientOreCache.getCount(selectedOreId, OreVariant.NORMAL) > 0) {
                            ClientOreCache.sendWithdrawOreRequest(selectedOreId, OreVariant.NORMAL);
                        }
                    }).dimensions(left + 10, top + PANEL_H - 24, btnW, 18).build());

            withdrawIonizedBtn = addDrawableChild(ButtonWidget.builder(
                    Text.literal(getWithdrawLabel(OreVariant.IONIZED)), btn -> {
                        if (selectedOreId != null && ClientOreCache.getCount(selectedOreId, OreVariant.IONIZED) > 0) {
                            ClientOreCache.sendWithdrawOreRequest(selectedOreId, OreVariant.IONIZED);
                        }
                    }).dimensions(left + 14 + btnW, top + PANEL_H - 24, btnW, 18).build());

            withdrawSpectralBtn = addDrawableChild(ButtonWidget.builder(
                    Text.literal(getWithdrawLabel(OreVariant.SPECTRAL)), btn -> {
                        if (selectedOreId != null && ClientOreCache.getCount(selectedOreId, OreVariant.SPECTRAL) > 0) {
                            ClientOreCache.sendWithdrawOreRequest(selectedOreId, OreVariant.SPECTRAL);
                        }
                    }).dimensions(left + 18 + btnW * 2, top + PANEL_H - 24, btnW, 18).build());
            refreshWithdrawButtons();
        } else if (activeTab == 1) {
            // Left column: scrollable 14-tier progression pickaxes (8 visible rows)
            int endPick = Math.min(recipes.size(), pickScroll + VISIBLE_PICK_ROWS);
            for (int i = pickScroll; i < endPick; i++) {
                final int idx = i;
                int row = i - pickScroll;
                ModPickaxes.PickaxeRecipe recipe = recipes.get(i);
                String prefix = (idx == selectedRecipeIdx) ? "§e▶ " : "§7T" + recipe.pickaxe().tier + " ";
                addDrawableChild(ButtonWidget.builder(Text.literal(prefix + recipe.displayName()), btn -> {
                    selectedRecipeIdx = idx;
                    rebuildWidgets();
                }).dimensions(left + 30, top + 50 + row * 22, 124, 19).build());
            }

            ModPickaxes.PickaxeRecipe selected = recipes.get(selectedRecipeIdx);
            boolean canCraft = ClientOreCache.canCraft(selected);
            craftButton = addDrawableChild(ButtonWidget.builder(
                    Text.literal(canCraft ? "§a✦ Craft Pickaxe" : "§7Missing Ores"), btn -> {
                        if (ClientOreCache.canCraft(selected)) {
                            ClientOreCache.sendCraftRequest(selected.pickaxeId());
                        }
                    }).dimensions(left + 162, top + PANEL_H - 28, 118, 20).build());
            craftButton.active = canCraft;

            boolean isPinned = selected.pickaxeId().equals(ClientOreCache.getPinnedPickaxeId());
            addDrawableChild(ButtonWidget.builder(
                    Text.literal(isPinned ? "§6Unpin Recipe" : "§ePin to HUD"), btn -> {
                        if (isPinned) {
                            ClientOreCache.setPinnedPickaxeId(null);
                        } else {
                            ClientOreCache.setPinnedPickaxeId(selected.pickaxeId());
                        }
                        rebuildWidgets();
                    }).dimensions(left + 286, top + PANEL_H - 28, 96, 20).build());
        } else if (activeTab == 2 && !itemRecipes.isEmpty()) {
            // Left column: scrollable craftable items & gears (7 visible rows)
            int endItem = Math.min(itemRecipes.size(), itemScroll + VISIBLE_ITEM_ROWS);
            for (int i = itemScroll; i < endItem; i++) {
                final int idx = i;
                int row = i - itemScroll;
                ModItems.CraftableItemRecipe recipe = itemRecipes.get(i);
                String prefix = (idx == selectedItemIdx) ? "§e▶ " : "";
                addDrawableChild(ButtonWidget.builder(Text.literal(prefix + recipe.displayName()), btn -> {
                    selectedItemIdx = idx;
                    rebuildWidgets();
                }).dimensions(left + 30, top + 50 + row * 24, 124, 20).build());
            }

            ModItems.CraftableItemRecipe selected = itemRecipes.get(selectedItemIdx);
            boolean canCraft = ClientOreCache.canCraftItem(selected, 1);
            boolean canCraft5 = ClientOreCache.canCraftItem(selected, 5);
            craftButton = addDrawableChild(ButtonWidget.builder(
                    Text.literal(canCraft ? "§a✦ Craft x1" : "§7Missing Ores"), btn -> {
                        if (ClientOreCache.canCraftItem(selected, 1)) {
                            ClientOreCache.sendCraftItemRequest(selected.id(), 1);
                        }
                    }).dimensions(left + 162, top + PANEL_H - 28, 126, 20).build());
            craftButton.active = canCraft;

            craftFiveButton = addDrawableChild(ButtonWidget.builder(
                    Text.literal(canCraft5 ? "§b✦ Craft x5" : "§7Craft x5"), btn -> {
                        if (ClientOreCache.canCraftItem(selected, 5)) {
                            ClientOreCache.sendCraftItemRequest(selected.id(), 5);
                        }
                    }).dimensions(left + 292, top + PANEL_H - 28, 90, 20).build());
            craftFiveButton.active = canCraft5;
        }
    }

    private String getWithdrawLabel(OreVariant variant) {
        String tag = variant == OreVariant.NORMAL ? "Normal"
                : (variant == OreVariant.IONIZED ? "§b⚡ Ionized" : "§d🌌 Spectral");
        if (selectedOreId == null) {
            return "§7Place " + tag;
        }
        long cnt = ClientOreCache.getCount(selectedOreId, variant);
        if (cnt > 0) {
            return "§a✦ Place " + tag;
        }
        return "§8No " + tag;
    }

    private void refreshWithdrawButtons() {
        if (withdrawNormalBtn != null) {
            withdrawNormalBtn.active = selectedOreId != null && ClientOreCache.getCount(selectedOreId, OreVariant.NORMAL) > 0;
            withdrawNormalBtn.setMessage(Text.literal(getWithdrawLabel(OreVariant.NORMAL)));
        }
        if (withdrawIonizedBtn != null) {
            withdrawIonizedBtn.active = selectedOreId != null && ClientOreCache.getCount(selectedOreId, OreVariant.IONIZED) > 0;
            withdrawIonizedBtn.setMessage(Text.literal(getWithdrawLabel(OreVariant.IONIZED)));
        }
        if (withdrawSpectralBtn != null) {
            withdrawSpectralBtn.active = selectedOreId != null && ClientOreCache.getCount(selectedOreId, OreVariant.SPECTRAL) > 0;
            withdrawSpectralBtn.setMessage(Text.literal(getWithdrawLabel(OreVariant.SPECTRAL)));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (activeTab == 0) {
            refreshWithdrawButtons();
        } else if (activeTab == 1 && craftButton != null && !recipes.isEmpty()) {
            ModPickaxes.PickaxeRecipe selected = recipes.get(selectedRecipeIdx);
            boolean canCraft = ClientOreCache.canCraft(selected);
            craftButton.active = canCraft;
            craftButton.setMessage(Text.literal(canCraft ? "§a✦ Craft Pickaxe" : "§7Missing Ores"));
        } else if (activeTab == 2 && craftButton != null && !itemRecipes.isEmpty()) {
            ModItems.CraftableItemRecipe selected = itemRecipes.get(selectedItemIdx);
            boolean canCraft = ClientOreCache.canCraftItem(selected, 1);
            craftButton.active = canCraft;
            craftButton.setMessage(Text.literal(canCraft ? "§a✦ Craft x1" : "§7Missing Ores"));
            if (craftFiveButton != null) {
                boolean canCraft5 = ClientOreCache.canCraftItem(selected, 5);
                craftFiveButton.active = canCraft5;
                craftFiveButton.setMessage(Text.literal(canCraft5 ? "§b✦ Craft x5" : "§7Craft x5"));
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (activeTab == 0) {
            int maxScroll = Math.max(0, getFilteredOres().size() - VISIBLE_ORE_ROWS);
            oreScroll = Math.max(0, Math.min(maxScroll, oreScroll - (int) Math.signum(amount)));
            return true;
        } else if (activeTab == 1) {
            int maxScroll = Math.max(0, recipes.size() - VISIBLE_PICK_ROWS);
            int next = Math.max(0, Math.min(maxScroll, pickScroll - (int) Math.signum(amount)));
            if (next != pickScroll) {
                pickScroll = next;
                rebuildWidgets();
            }
            return true;
        } else if (activeTab == 2) {
            int maxScroll = Math.max(0, itemRecipes.size() - VISIBLE_ITEM_ROWS);
            int next = Math.max(0, Math.min(maxScroll, itemScroll - (int) Math.signum(amount)));
            if (next != itemScroll) {
                itemScroll = next;
                rebuildWidgets();
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (activeTab == 0 && button == 0) {
            int left = (width - PANEL_W) / 2;
            int top = (height - PANEL_H) / 2;
            int listLeft = left + 10;
            int listTop = top + 70;
            int listRight = left + PANEL_W - 10;
            int rowStart = listTop + 18;
            int rowH = 16;
            if (mouseX >= listLeft + 2 && mouseX <= listRight - 8 && mouseY >= rowStart && mouseY < rowStart + VISIBLE_ORE_ROWS * rowH) {
                int clickedRow = (int) ((mouseY - rowStart) / rowH);
                List<OreRegistry.OreDefinition> ores = getFilteredOres();
                int idx = oreScroll + clickedRow;
                if (idx >= 0 && idx < ores.size()) {
                    OreRegistry.OreDefinition ore = ores.get(idx);
                    if (ClientOreCache.getTotalCount(ore.id()) > 0) {
                        selectedOreId = ore.id();
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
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

        // Sleek gradient panel & double border
        context.fillGradient(left, top, left + PANEL_W, top + PANEL_H, 0xEE141126, 0xEE090812);
        context.fillGradient(left + 1, top + 1, left + PANEL_W - 1, top + 22, 0xCC28204A, 0xCC16122B);
        context.drawBorder(left, top, PANEL_W, PANEL_H, 0xFF6B58A8);

        // Header title, discovered ores & total mined
        int discovered = ClientOreCache.getDiscoveredOreCount();
        int totalOres = OreRegistry.getAll().size();
        context.drawTextWithShadow(textRenderer, "§f§lGregvregs RNG §7• §b" + discovered + "/" + totalOres + " Ores", left + 10, top + 7, 0xFFFFFFFF);
        String minedStr = "§7Mined: §f" + NUM_FMT.format(ClientOreCache.getTotalMined());
        context.drawTextWithShadow(textRenderer, minedStr,
                left + PANEL_W - textRenderer.getWidth(minedStr) - 10, top + 7, 0xFFFFFFFF);

        if (activeTab == 0) {
            renderOreEncyclopedia(context, left, top, mouseX, mouseY);
        } else if (activeTab == 1) {
            renderPickaxeForge(context, left, top);
        } else {
            renderItemForge(context, left, top);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private void renderOreEncyclopedia(DrawContext context, int left, int top, int mouseX, int mouseY) {
        int listLeft = left + 10;
        int listTop = top + 70;
        int listRight = left + PANEL_W - 10;
        int listBottom = top + PANEL_H - 28;

        context.fill(listLeft, listTop, listRight, listBottom, 0xAA07060F);
        context.drawBorder(listLeft, listTop, listRight - listLeft, listBottom - listTop, 0x664A3D70);

        // Column headers
        context.drawTextWithShadow(textRenderer, "§7Ore", listLeft + 24, listTop + 4, 0xFFAAAAAA);
        context.drawTextWithShadow(textRenderer, "§7Tier / Rarity", listLeft + 132, listTop + 4, 0xFFAAAAAA);
        context.drawTextWithShadow(textRenderer, "§fNormal", listLeft + 246, listTop + 4, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "§b⚡Ion", listLeft + 294, listTop + 4, 0xFF55FFFF);
        context.drawTextWithShadow(textRenderer, "§d🌌Spc", listLeft + 332, listTop + 4, 0xFFFF55FF);
        context.fill(listLeft + 2, listTop + 15, listRight - 2, listTop + 16, 0x55FFFFFF);

        List<OreRegistry.OreDefinition> ores = getFilteredOres();
        int rowH = 16;
        int y = listTop + 18;

        if (ores.isEmpty()) {
            context.drawTextWithShadow(textRenderer, "§7No ores discovered for this filter yet.", listLeft + 14, y + 8, 0xFF888888);
            return;
        }

        int endIdx = Math.min(ores.size(), oreScroll + VISIBLE_ORE_ROWS);
        for (int i = oreScroll; i < endIdx; i++) {
            OreRegistry.OreDefinition ore = ores.get(i);
            long norm = ClientOreCache.getCount(ore.id(), OreVariant.NORMAL);
            long ion = ClientOreCache.getCount(ore.id(), OreVariant.IONIZED);
            long spc = ClientOreCache.getCount(ore.id(), OreVariant.SPECTRAL);
            boolean discovered = (norm + ion + spc) > 0;

            boolean isSelected = ore.id().equals(selectedOreId);
            boolean hovered = mouseX >= listLeft + 2 && mouseX <= listRight - 8 && mouseY >= y && mouseY < y + rowH;
            if (isSelected) {
                context.fill(listLeft + 2, y, listRight - 8, y + rowH, 0x5555DDFF);
            } else if (hovered) {
                context.fill(listLeft + 2, y, listRight - 8, y + rowH, 0x336B58A8);
            } else if ((i & 1) == 0) {
                context.fill(listLeft + 2, y, listRight - 8, y + rowH, 0x22FFFFFF);
            }

            // Always show every ore's 3D icon & full name in the Encyclopedia Index!
            context.drawItem(new ItemStack(ore.block()), listLeft + 4, y);
            String prefix = discovered ? "§a✔ " : "§8○ ";
            int nameColor = discovered ? ore.hudColor() : 0xFFBBBBBB;
            context.drawTextWithShadow(textRenderer, prefix + ore.displayName(), listLeft + 24, y + 4, nameColor);

            String rarityText = ore.caveBaseBlock()
                    ? "Cave Wall"
                    : (ore.tier() == OreTier.LAYER
                    ? "Layer"
                    : "1/" + NUM_FMT.format((long) ore.baseRarity()) + (ore.isCaveExclusive() ? " §d[Cave]" : ""));
            context.drawTextWithShadow(textRenderer, rarityText, listLeft + 132, y + 4, ore.tier().getColor());

            context.drawTextWithShadow(textRenderer, NUM_FMT.format(norm), listLeft + 246, y + 4, norm > 0 ? 0xFFFFFFFF : 0xFF555555);
            context.drawTextWithShadow(textRenderer, NUM_FMT.format(ion), listLeft + 294, y + 4, ion > 0 ? 0xFF55FFFF : 0xFF555555);
            context.drawTextWithShadow(textRenderer, NUM_FMT.format(spc), listLeft + 332, y + 4, spc > 0 ? 0xFFFF55FF : 0xFF555555);

            y += rowH;
        }

        // Scrollbar thumb
        if (ores.size() > VISIBLE_ORE_ROWS) {
            int trackTop = listTop + 18;
            int trackH = VISIBLE_ORE_ROWS * rowH;
            int thumbH = Math.max(16, trackH * VISIBLE_ORE_ROWS / ores.size());
            int maxScroll = ores.size() - VISIBLE_ORE_ROWS;
            int thumbY = trackTop + (trackH - thumbH) * oreScroll / maxScroll;
            context.fill(listRight - 5, trackTop, listRight - 2, trackTop + trackH, 0x33FFFFFF);
            context.fill(listRight - 5, thumbY, listRight - 2, thumbY + thumbH, 0xCC9B7BFF);
        }
    }

    private void renderPickaxeForge(DrawContext context, int left, int top) {
        if (recipes.isEmpty()) return;

        // Draw 3D pickaxe icon next to each visible left-column selector button
        int endPick = Math.min(recipes.size(), pickScroll + VISIBLE_PICK_ROWS);
        for (int i = pickScroll; i < endPick; i++) {
            int row = i - pickScroll;
            ModPickaxes.PickaxeRecipe r = recipes.get(i);
            int iconY = top + 51 + row * 22;
            if (i == selectedRecipeIdx) {
                context.fill(left + 9, iconY - 1, left + 27, iconY + 17, 0x55FFCC33);
            }
            context.drawItem(new ItemStack(r.pickaxe()), left + 10, iconY);
        }
        // Pickaxe list scrollbar
        if (recipes.size() > VISIBLE_PICK_ROWS) {
            int trackTop = top + 50;
            int trackH = VISIBLE_PICK_ROWS * 22 - 3;
            int thumbH = Math.max(18, trackH * VISIBLE_PICK_ROWS / recipes.size());
            int maxScroll = recipes.size() - VISIBLE_PICK_ROWS;
            int thumbY = trackTop + (trackH - thumbH) * pickScroll / maxScroll;
            context.fill(left + 156, trackTop, left + 159, trackTop + trackH, 0x33FFFFFF);
            context.fill(left + 156, thumbY, left + 159, thumbY + thumbH, 0xCCFFCC44);
        }

        ModPickaxes.PickaxeRecipe recipe = recipes.get(selectedRecipeIdx);
        LunaPickaxe pick = recipe.pickaxe();

        int boxX = left + 162;
        int boxY = top + 50;
        int boxW = PANEL_W - 172;
        int boxH = PANEL_H - 84;
        context.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0xAA07060F);
        context.drawBorder(boxX, boxY, boxW, boxH, 0x664A3D70);

        int x = boxX + 8;
        int y = boxY + 6;
        context.drawItem(new ItemStack(pick), x, y);
        context.drawTextWithShadow(textRenderer, "§e§l" + recipe.displayName(), x + 20, y + 1, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "§7Tier " + pick.tier + " Pickaxe", x + 20, y + 11, 0xFFAAAAAA);
        y += 22;

        context.drawTextWithShadow(textRenderer,
                String.format("§bLayer: x%.1f  §dCave Ore: x%.1f  Type: x%.1f", pick.layerLuck, pick.caveOreLuck, pick.caveTypeLuck),
                x, y, 0xFFFFFFFF);
        y += 11;
        String ability = pick.explosionType > 0
                ? pick.abilityDescription + " (1/" + Math.round(1.0f / pick.procRate) + ")"
                : "None";
        context.drawTextWithShadow(textRenderer, "§6Ability: §f" + ability, x, y, 0xFFFFFFFF);
        y += 13;

        context.fill(boxX + 6, y, boxX + boxW - 6, y + 1, 0x44FFFFFF);
        y += 3;
        context.drawTextWithShadow(textRenderer, "§7Required Ores:", x, y, 0xFFAAAAAA);
        y += 10;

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
            context.drawTextWithShadow(textRenderer, progress,
                    boxX + boxW - textRenderer.getWidth(progress) - 8, y, 0xFFFFFFFF);
            y += 10;
        }
    }

    private void renderItemForge(DrawContext context, int left, int top) {
        if (itemRecipes.isEmpty()) return;

        int endItem = Math.min(itemRecipes.size(), itemScroll + VISIBLE_ITEM_ROWS);
        for (int i = itemScroll; i < endItem; i++) {
            ModItems.CraftableItemRecipe r = itemRecipes.get(i);
            int row = i - itemScroll;
            int iconY = top + 52 + row * 24;
            if (i == selectedItemIdx) {
                context.fill(left + 9, iconY - 1, left + 27, iconY + 17, 0x5555DDFF);
            }
            context.drawItem(new ItemStack(r.item()), left + 10, iconY);
        }
        if (itemRecipes.size() > VISIBLE_ITEM_ROWS) {
            context.drawTextWithShadow(textRenderer, "§8Scroll ↕ (" + (itemScroll + 1) + "-" + endItem + "/" + itemRecipes.size() + ")",
                    left + 14, top + PANEL_H - 18, 0xFF888888);
        }

        ModItems.CraftableItemRecipe recipe = itemRecipes.get(selectedItemIdx);
        int boxX = left + 162;
        int boxY = top + 50;
        int boxW = PANEL_W - 172;
        int boxH = PANEL_H - 84;
        context.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0xAA07060F);
        context.drawBorder(boxX, boxY, boxW, boxH, 0x664A3D70);

        int x = boxX + 8;
        int y = boxY + 6;
        context.drawItem(new ItemStack(recipe.item()), x, y);
        context.drawTextWithShadow(textRenderer, "§b§l" + recipe.displayName(), x + 20, y + 1, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "§7Craftable Utility Item", x + 20, y + 11, 0xFFAAAAAA);
        y += 22;

        // Wrap description cleanly across 2 lines if needed
        for (var line : textRenderer.wrapLines(Text.literal("§f" + recipe.description()), boxW - 16)) {
            context.drawTextWithShadow(textRenderer, line, x, y, 0xFFFFFFFF);
            y += 10;
        }
        y += 4;

        context.fill(boxX + 6, y, boxX + boxW - 6, y + 1, 0x44FFFFFF);
        y += 5;
        context.drawTextWithShadow(textRenderer, "§7Required Ores:", x, y, 0xFFAAAAAA);
        y += 11;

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
            context.drawTextWithShadow(textRenderer, progress,
                    boxX + boxW - textRenderer.getWidth(progress) - 8, y, 0xFFFFFFFF);
            y += 11;
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
