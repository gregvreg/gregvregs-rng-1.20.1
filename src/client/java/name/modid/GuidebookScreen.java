package name.modid;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Create-inspired Interactive Ponder Guidebook (opened via [K] or right-clicking the REx Ponder Guidebook).
 * Features a dark blueprint + brass aesthetic, 8 illustrated chapters, a live 60 FPS animated Ponder
 * diorama stage with Play/Pause & 3-step timeline scrubbing, and synchronized tutorial callouts.
 */
public class GuidebookScreen extends Screen {

    private static final int PANEL_W = 416;
    private static final int PANEL_H = 246;
    private static final int STEP_DURATION_TICKS = 110; // 5.5s per Ponder step
    private static final NumberFormat NUM_FMT = NumberFormat.getIntegerInstance(Locale.US);

    private record PonderStep(String headline, List<String> lines) {}

    private record Chapter(
            String title,
            String subtitle,
            ItemConvertible icon,
            int accentColor,
            List<PonderStep> steps
    ) {}

    private List<Chapter> chapters;
    private int activeChapter = 0;
    private int activeStep = 0;
    private int animTicks = 0;
    private boolean paused = false;

    public GuidebookScreen() {
        super(Text.literal("REx Ponder Guidebook"));
    }

    private void buildChapters() {
        chapters = List.of(
                new Chapter(
                        "Getting Started",
                        "Worlds, Portals & On-Exposure Mining",
                        ModItems.REX_PORTAL,
                        0xFF42E685,
                        List.of(
                                new PonderStep("1. Open the REx Portal [P]", List.of(
                                        "§fPress §e[P] §for right-click the §dREx Portal §fto travel between",
                                        "§aWorld 1 • Natura §7(9 layers, 1,260m) §fand §bSubworld 1 • Luna Refuge§f.",
                                        "§7In mining worlds you are 1-block tall, with Night Vision & No Fall Damage!"
                                )),
                                new PonderStep("2. On-Exposure Ore Generation", List.of(
                                        "§fUnderground rock is §8Unrevealed§f until you expose its faces.",
                                        "§fEvery newly revealed block rolls independently using your §bLayer Luck§f.",
                                        "§7Mined ores go straight into your infinite §e[G] Virtual Inventory§7."
                                )),
                                new PonderStep("3. Mine Capacity & Resets", List.of(
                                        "§fExcavate freely! When the mine reaches §e100% capacity§f, it resets",
                                        "§fautomatically and teleports everyone safely back to the surface.",
                                        "§7Use §bSurface Recall §7or §dDepth Warp Core §7to move fast."
                                ))
                        )
                ),
                new Chapter(
                        "Luck & Variants",
                        "3 Luck Stats, Ionized & Spectral",
                        ModBlocks.ASTRAL_GALAXY,
                        0xFF64D2FF,
                        List.of(
                                new PonderStep("1. The Three Luck Multipliers", List.of(
                                        "§b• Layer Luck: §fBoosts layer ore rolls (§eP = min(0.85, Luck / Rarity)§f).",
                                        "§d• Cave Ore Luck: §fBoosts rare ores rolling inside caverns.",
                                        "§6• Cave Type Luck: §fIncreases Frozen, Geode, Prismatic & Gilded caves!"
                                )),
                                new PonderStep("2. Order-Independent Rolling", List.of(
                                        "§fEvery eligible ore rolls independently on each exposed face.",
                                        "§fIf multiple ores succeed at once, the §erarest ore ALWAYS wins§f!",
                                        "§7Common ores can never overwrite an Exotic+ or Zenith roll."
                                )),
                                new PonderStep("3. ⚡ Ionized & 🌌 Spectral Variants", List.of(
                                        "§fEvery non-Layer ore rolls an extra §b⚡ Ionized §fchance (1/110 → 1/10).",
                                        "§fIf Ionized succeeds, it rolls a §d1/15 🌌 Spectral §fupgrade!",
                                        "§7Boost variants with §dIon Storm§7, §5Singularity Magnet §7& §bVariant Charm§7."
                                ))
                        )
                ),
                new Chapter(
                        "Pickaxe Tree",
                        "14-Tier Progression & AoE Shapes",
                        ModPickaxes.GAIA_WORLDBREAKER,
                        0xFFFFC947,
                        List.of(
                                new PonderStep("1. Dual-World Progression (T0 → T13)", List.of(
                                        "§fProgress smoothly through §e14 unbreakable pickaxes §fweaving together",
                                        "§aWorld 1 • Natura §fand §bSubworld 1 • Luna Refuge §fores!",
                                        "§7Open §e[G] → Pickaxes §7and scroll to inspect every tier & Pin Recipes."
                                )),
                                new PonderStep("2. Unique AoE Mining Abilities", List.of(
                                        "§fHigher pickaxes trigger §613 distinct AoE shapes§f: Horizontal Slices,",
                                        "§fForward Drills, Cross Slashes, Diamond Bursts, Ice Novas & Spheres!",
                                        "§7AoE blasts auto-collect ores and §aNEVER destroy Exotic+ blocks§7."
                                )),
                                new PonderStep("3. Endgame Scaling", List.of(
                                        "§fTier 12 §aGaia Worldbreaker §7(x34 Luck, r=6 Quake) §fand Tier 13",
                                        "§dZenith Annihilator §7(x50 Luck, r=7 Cataclysm) §funlock Zenith hunting!",
                                        "§7Combine with Mastery Ranks & Elixirs for massive stacked Luck."
                                ))
                        )
                ),
                new Chapter(
                        "Mastery & Streaks",
                        "Permanent Ranks & Hot Streak",
                        ModBlocks.ZENITH_CORE,
                        0xFFD873FF,
                        List.of(
                                new PonderStep("1. Permanent Mining Mastery Ranks", List.of(
                                        "§fEvery block you mine counts toward §e7 Permanent Mastery Ranks§f:",
                                        "§7Novice → §aProspector §7→ §bGeologist §7→ §9Excavator §7→ §5Voidwalker",
                                        "§7→ §6Cosmic Sovereign §7→ §d§lZenith Ascendant §7(up to §e+125% Layer Luck§7)!"
                                )),
                                new PonderStep("2. Active Mining Hot Streak", List.of(
                                        "§fMining continuously builds a §6🔥 Hot Streak §f(up to §e50x§f)!",
                                        "§fAt max streak you gain an extra §a+25% Layer Luck §fwhile digging.",
                                        "§7Pause for more than 4 seconds and the streak cools down."
                                )),
                                new PonderStep("3. Multiplicative Stacking", List.of(
                                        "§fFinal Layer Luck = §bPickaxe §7× §dEvent §7× §eMastery §7× §aStreak",
                                        "§7× §5Gears §7× §bCosmic Luck Elixir§f!",
                                        "§7Check your live rank & next milestone right on the Mining HUD."
                                ))
                        )
                ),
                new Chapter(
                        "Themed Caves",
                        "Forward Carving & Strict Isolation",
                        ModBlocks.PRISMARA,
                        0xFF55E6FF,
                        List.of(
                                new PonderStep("1. Forward-Carving Caverns", List.of(
                                        "§fAs you mine deeper, caves carve §eforward along your look direction§f",
                                        "§fwith a clean 2-block doorway—never swallowing your tunnel!",
                                        "§7Discovery is silent with a clean actionbar alert."
                                )),
                                new PonderStep("2. Strict Cave Isolation", List.of(
                                        "§b• Frozen Cave: §fFrozen Ice + Frostbite, Glacier Heart & §bCryo Monarch§f.",
                                        "§d• Geode Cave: §fGeode Stone + Geode Crystal, Amethyst & §dGeode Leviathan§f.",
                                        "§5• Prismatic Cave: §fChroma Shard, Prismara & §dChromatic Nexus§f."
                                )),
                                new PonderStep("3. Gilded Vaults & Cave Hunting", List.of(
                                        "§6• Gilded Cave: §fGilded Relic, Aurelia, §eSovereign Aurora §f+ cross-layer",
                                        "§fExotic+ ores at §e2.5x reduced rarity§f!",
                                        "§7Use §bCave Locator §7and §6Cave Resonator Coil §7to spawn more caves."
                                ))
                        )
                ),
                new Chapter(
                        "Gears & Items",
                        "Passive Coils, Bombs & Utilities",
                        ModItems.ORE_RADAR,
                        0xFFFF8844,
                        List.of(
                                new PonderStep("1. Passive Hotbar/Offhand Gears", List.of(
                                        "§e• Hyper Speed Coil: §fSpeed II + Haste I   §b• Gravity Coil: §fJump III",
                                        "§5• Singularity Magnet: §f+25% Layer & Variant Luck",
                                        "§d• Astral Variant Charm: §f+50% Ionized/Spectral  §6• Cave Coil: §f+40% Caves"
                                )),
                                new PonderStep("2. Active Tools & Radar", List.of(
                                        "§b• Exotic+ Ore Radar: §fScans 24m for exposed Exotic+ ores with a trail.",
                                        "§a• Surface Recall: §fInstant warp back to Natura or Luna surface.",
                                        "§d• Depth Warp Core: §fJumps straight down to the next deeper layer!"
                                )),
                                new PonderStep("3. Bombs, Elixirs & Catalysts", List.of(
                                        "§c• Cluster Bomb (r=4) §f& §6Hypernova Bomb (r=7)§f: Huge safe blasts.",
                                        "§b• Cosmic Luck Elixir: §f2x Layer & Cave Luck for 3m (stacks to 10m).",
                                        "§5• Event Catalyst: §fTriggers a random Topbar Server Event!"
                                ))
                        )
                ),
                new Chapter(
                        "Events & Exotic+",
                        "Protected Ores & 10s Spawn Bars",
                        ModBlocks.TERRANOVA_ZENITH,
                        0xFFFF4D88,
                        List.of(
                                new PonderStep("1. Protected Exotic+ Ores", List.of(
                                        "§fAll §dExotic → Zenith §fores are §a100% Protected§f from AoE blasts",
                                        "§fand bombs—if an AoE hits hidden rock that rolls Exotic+, it reveals it!",
                                        "§7Mine them cleanly by hand to add them to your Encyclopedia."
                                )),
                                new PonderStep("2. Priority 10-Second Spawn Bar", List.of(
                                        "§fWhen an Exotic+ ore spawns, a mysterious §l§o10-second banner §fappears",
                                        "§fat top-center without spoiling coordinates! Higher rarities always take",
                                        "§fpriority over lower-tier announcements."
                                )),
                                new PonderStep("3. Topbar Events & Trophy Blocks", List.of(
                                        "§eEvents: §fMeteor Shower, Ion Storm, Cave Surge, Cosmic Eclipse &",
                                        "§fPrismatic Bloom boost server-wide luck automatically!",
                                        "§7Click any discovered ore in §e[G] §7to withdraw a placeable Trophy Block!"
                                ))
                        )
                ),
                new Chapter(
                        "Controls & Tips",
                        "Keybinds, HUD & Commands",
                        ModItems.GUIDEBOOK,
                        0xFF88CCFF,
                        List.of(
                                new PonderStep("1. Essential Keybinds", List.of(
                                        "§e[G] §f— Open Encyclopedia, Pickaxe Forge & Items/Gears Menu",
                                        "§a[P] §f— Open REx Portal World & Subworld Selector",
                                        "§6[K] §f— Open this Create-Style Ponder Guidebook  |  §b[H] §f— Toggle HUD"
                                )),
                                new PonderStep("2. Pin Recipes to Your HUD", List.of(
                                        "§fSelect any pickaxe in §e[G] → Pickaxes §fand click §ePin to HUD§f.",
                                        "§fYour live ore progress stays visible on screen while you mine!",
                                        "§7Click §bCraft x5 §7in the Items tab for bulk bombs & elixirs."
                                )),
                                new PonderStep("3. Admin & Testing Commands", List.of(
                                        "§b/rng event <type> §7— Trigger a Server Event immediately",
                                        "§b/rng cave <type> §7— Carve a themed cave ahead of you",
                                        "§b/rng resetmine §7— Reset the current mine  |  §b/rng testspawn <ore>"
                                ))
                        )
                )
        );
    }

    @Override
    protected void init() {
        buildChapters();
        rebuildWidgets();
    }

    private void rebuildWidgets() {
        clearChildren();
        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;

        // Left chapter index buttons (leave 20px on left for 3D icon)
        for (int i = 0; i < chapters.size(); i++) {
            final int idx = i;
            Chapter ch = chapters.get(i);
            String label = (idx == activeChapter ? "§e▶ " : "§7") + ch.title();
            addDrawableChild(ButtonWidget.builder(Text.literal(label), btn -> {
                activeChapter = idx;
                activeStep = 0;
                animTicks = 0;
                rebuildWidgets();
            }).dimensions(left + 28, top + 34 + i * 24, 114, 20).build());
        }

        // Top-right Close button
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), btn -> close())
                .dimensions(left + PANEL_W - 54, top + 7, 46, 16).build());

        // Ponder Stage controls: Play/Pause + Step 1 / 2 / 3
        int stageLeft = left + 150;
        int ctrlY = top + 137;
        addDrawableChild(ButtonWidget.builder(Text.literal(paused ? "§a▶ Play" : "§e⏸ Pause"), btn -> {
            paused = !paused;
            rebuildWidgets();
        }).dimensions(stageLeft, ctrlY, 54, 16).build());

        for (int s = 0; s < 3; s++) {
            final int stepIdx = s;
            String sLbl = (activeStep == s ? "§6● Step " : "§7○ Step ") + (s + 1);
            addDrawableChild(ButtonWidget.builder(Text.literal(sLbl), btn -> {
                activeStep = stepIdx;
                animTicks = 0;
                rebuildWidgets();
            }).dimensions(stageLeft + 58 + s * 66, ctrlY, 62, 16).build());
        }

        // Bottom Prev / Next Chapter buttons
        addDrawableChild(ButtonWidget.builder(Text.literal("◀ Prev"), btn -> {
            activeChapter = (activeChapter - 1 + chapters.size()) % chapters.size();
            activeStep = 0;
            animTicks = 0;
            rebuildWidgets();
        }).dimensions(left + 150, top + PANEL_H - 22, 62, 16).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Open [G] Menu"), btn -> {
            if (client != null) client.setScreen(new RngMenuScreen());
        }).dimensions(left + 224, top + PANEL_H - 22, 110, 16).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Next ▶"), btn -> {
            activeChapter = (activeChapter + 1) % chapters.size();
            activeStep = 0;
            animTicks = 0;
            rebuildWidgets();
        }).dimensions(left + PANEL_W - 70, top + PANEL_H - 22, 62, 16).build());
    }

    @Override
    public void tick() {
        super.tick();
        if (!paused) {
            animTicks++;
            if (animTicks >= STEP_DURATION_TICKS) {
                animTicks = 0;
                activeStep = (activeStep + 1) % 3;
                rebuildWidgets();
            }
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);

        int left = (width - PANEL_W) / 2;
        int top = (height - PANEL_H) / 2;
        Chapter ch = chapters.get(activeChapter);

        // Outer Create-style slate + brass frame
        ctx.fill(left - 2, top - 2, left + PANEL_W + 2, top + PANEL_H + 2, 0xFF0A0D16);
        ctx.fill(left, top, left + PANEL_W, top + PANEL_H, 0xF2121826);

        // Header bar
        ctx.fillGradient(left, top, left + PANEL_W, top + 28, 0xFF282218, 0xFF151924);
        drawBorder(ctx, left, top, PANEL_W, PANEL_H, 0xFFD4A84E);
        ctx.fill(left + 1, top + 28, left + PANEL_W - 1, top + 29, 0xAA8A6C32);

        // Header title + gear emblem
        ctx.drawItem(new ItemStack(ModItems.GUIDEBOOK), left + 7, top + 6);
        ctx.drawTextWithShadow(textRenderer, "§6✦ REx Ponder Guidebook §8— §f" + ch.title(), left + 28, top + 6, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "§7" + ch.subtitle(), left + 28, top + 16, 0xAAAAAA);

        // Left index column divider + 3D chapter icons
        ctx.fill(left + 145, top + 29, left + 146, top + PANEL_H - 1, 0x668A6C32);
        for (int i = 0; i < chapters.size(); i++) {
            Chapter c = chapters.get(i);
            int rowY = top + 34 + i * 24;
            if (i == activeChapter) {
                ctx.fill(left + 5, rowY, left + 8, rowY + 20, c.accentColor());
            }
            ctx.drawItem(new ItemStack(c.icon()), left + 10, rowY + 2);
        }

        // Ponder Blueprint Stage (top right)
        int stageX = left + 150;
        int stageY = top + 34;
        int stageW = PANEL_W - 158;
        int stageH = 98;
        renderBlueprintStage(ctx, stageX, stageY, stageW, stageH, ch, delta);

        // Step tutorial card (bottom right)
        int cardY = top + 157;
        int cardH = 62;
        ctx.fill(stageX, cardY, stageX + stageW, cardY + cardH, 0xCC0D121E);
        drawBorder(ctx, stageX, cardY, stageW, cardH, (ch.accentColor() & 0x00FFFFFF) | 0x88000000);

        PonderStep step = ch.steps().get(Math.min(activeStep, ch.steps().size() - 1));
        ctx.drawTextWithShadow(textRenderer, "§e" + step.headline(), stageX + 8, cardY + 7, 0xFFFFFF);
        int lineY = cardY + 21;
        for (String line : step.lines()) {
            ctx.drawTextWithShadow(textRenderer, line, stageX + 8, lineY, 0xDDDDDD);
            lineY += 12;
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderBlueprintStage(DrawContext ctx, int x, int y, int w, int h, Chapter ch, float delta) {
        // Blueprint background
        ctx.fillGradient(x, y, x + w, y + h, 0xFF0E1B30, 0xFF0A1324);
        // Blueprint grid lines
        for (int gx = x + 16; gx < x + w; gx += 16) {
            ctx.fill(gx, y + 1, gx + 1, y + h - 1, 0x185599DD);
        }
        for (int gy = y + 16; gy < y + h; gy += 16) {
            ctx.fill(x + 1, gy, x + w - 1, gy + 1, 0x185599DD);
        }
        drawBorder(ctx, x, y, w, h, 0xFF3E6899);

        // Top-left Create-style PONDER badge
        ctx.fill(x + 4, y + 4, x + 68, y + 15, 0xAA1C2738);
        ctx.drawTextWithShadow(textRenderer, "§6⚙ PONDER", x + 8, y + 6, 0xFFFFFF);

        float t = (animTicks + (paused ? 0.0f : delta)) / 20.0f;
        int cx = x + w / 2;
        int cy = y + h / 2 - 2;

        switch (activeChapter) {
            case 0 -> renderPonderGettingStarted(ctx, x, y, w, h, cx, cy, t);
            case 1 -> renderPonderLuckVariants(ctx, x, y, w, h, cx, cy, t);
            case 2 -> renderPonderPickaxeTree(ctx, x, y, w, h, cx, cy, t);
            case 3 -> renderPonderMastery(ctx, x, y, w, h, cx, cy, t);
            case 4 -> renderPonderCaves(ctx, x, y, w, h, cx, cy, t);
            case 5 -> renderPonderGears(ctx, x, y, w, h, cx, cy, t);
            case 6 -> renderPonderEventsExotic(ctx, x, y, w, h, cx, cy, t);
            default -> renderPonderControls(ctx, x, y, w, h, cx, cy, t);
        }

        // Bottom Create-style Ponder timeline progress bar
        int barX = x + 6;
        int barY = y + h - 7;
        int barW = w - 12;
        ctx.fill(barX, barY, barX + barW, barY + 3, 0x66000000);
        float totalProg = (activeStep + Math.min(1.0f, animTicks / (float) STEP_DURATION_TICKS)) / 3.0f;
        int fillW = (int) (barW * totalProg);
        ctx.fill(barX, barY, barX + fillW, barY + 3, ch.accentColor());
        // Step dividers
        ctx.fill(barX + barW / 3, barY - 1, barX + barW / 3 + 1, barY + 4, 0xCCFFFFFF);
        ctx.fill(barX + (barW * 2) / 3, barY - 1, barX + (barW * 2) / 3 + 1, barY + 4, 0xCCFFFFFF);
    }

    private void renderPonderGettingStarted(DrawContext ctx, int x, int y, int w, int h, int cx, int cy, float t) {
        int bob = (int) Math.round(Math.sin(t * 3.0) * 3.0);
        // Portal on left -> arrow -> Natura & Luna blocks
        ctx.drawItem(new ItemStack(ModItems.REX_PORTAL), x + 28, cy - 8 + bob);
        ctx.drawTextWithShadow(textRenderer, "§dPortal [P]", x + 16, cy + 14, 0xFFFFFF);

        int arrowX = x + 68 + (int) ((t * 20) % 24);
        ctx.drawTextWithShadow(textRenderer, "§e➜➜", arrowX, cy - 4, 0xFFFFFF);

        // Natura side
        ctx.fill(cx - 10, y + 18, cx + 52, y + 66, 0x4422AA55);
        drawBorder(ctx, cx - 10, y + 18, 62, 48, 0xAA42E685);
        ctx.drawItem(new ItemStack(ModBlocks.EMERALD_VEIN), cx + 13, y + 26 - bob / 2);
        ctx.drawTextWithShadow(textRenderer, "§aNatura", cx + 4, y + 46, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "§71,260m", cx + 6, y + 55, 0xAAAAAA);

        // Luna side
        ctx.fill(cx + 60, y + 18, cx + 122, y + 66, 0x443377CC);
        drawBorder(ctx, cx + 60, y + 18, 62, 48, 0xAA64C8FF);
        ctx.drawItem(new ItemStack(ModBlocks.LUNARITE), cx + 83, y + 26 + bob / 2);
        ctx.drawTextWithShadow(textRenderer, "§bLuna", cx + 78, y + 46, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "§7573m", cx + 78, y + 55, 0xAAAAAA);
    }

    private void renderPonderLuckVariants(DrawContext ctx, int x, int y, int w, int h, int cx, int cy, float t) {
        int bob = (int) Math.round(Math.sin(t * 3.2) * 3.0);
        // Normal -> Ionized -> Spectral showcase
        ctx.fill(x + 18, y + 22, x + 82, y + 72, 0x4422283A);
        ctx.drawItem(new ItemStack(ModBlocks.ULTRANIUM), x + 42, y + 30);
        ctx.drawTextWithShadow(textRenderer, "§fNormal", x + 32, y + 54, 0xFFFFFF);

        ctx.drawTextWithShadow(textRenderer, "§b➜", x + 88, y + 42, 0xFFFFFF);

        ctx.fill(x + 100, y + 22, x + 164, y + 72, 0x55184466);
        drawBorder(ctx, x + 100, y + 22, 64, 50, 0xFF33DDFF);
        ctx.drawItem(new ItemStack(ModBlocks.ULTRANIUM), x + 124, y + 30 + bob);
        ctx.drawTextWithShadow(textRenderer, "§b⚡ Ionized", x + 107, y + 54, 0xFFFFFF);

        ctx.drawTextWithShadow(textRenderer, "§d➜", x + 170, y + 42, 0xFFFFFF);

        ctx.fill(x + 182, y + 22, x + 248, y + 72, 0x66441866);
        drawBorder(ctx, x + 182, y + 22, 66, 50, 0xFFFF55FF);
        ctx.drawItem(new ItemStack(ModBlocks.ULTRANIUM), x + 207, y + 30 - bob);
        ctx.drawTextWithShadow(textRenderer, "§d🌌 Spectral", x + 187, y + 54, 0xFFFFFF);
    }

    private void renderPonderPickaxeTree(DrawContext ctx, int x, int y, int w, int h, int cx, int cy, float t) {
        ItemConvertible[] picks = {
                ModPickaxes.DEFAULT_PICKAXE,
                ModPickaxes.VERDANT_PICK,
                ModPickaxes.BASALT_CRUSHER,
                ModPickaxes.JADE_EXCAVATOR,
                ModPickaxes.OBSIDIAN_REAVER,
                ModPickaxes.MARBLE_SOVEREIGN,
                ModPickaxes.GAIA_WORLDBREAKER,
                ModPickaxes.ZENITH_ANNIHILATOR
        };
        int highlight = ((int) (t * 1.8f)) % picks.length;
        for (int i = 0; i < picks.length; i++) {
            int px = x + 14 + i * 30;
            int py = cy - 6 + (i == highlight ? -4 : 0);
            if (i == highlight) {
                ctx.fill(px - 3, py - 3, px + 19, py + 19, 0x66FFCC44);
                drawBorder(ctx, px - 3, py - 3, 22, 22, 0xFFFFD855);
            }
            ctx.drawItem(new ItemStack(picks[i]), px, py);
        }
        ctx.drawTextWithShadow(textRenderer, "§e14 Tiers: §aNatura §7+ §bLuna Refuge §7→ §dZenith Annihilator",
                x + 14, y + h - 22, 0xFFFFFF);
    }

    private void renderPonderMastery(DrawContext ctx, int x, int y, int w, int h, int cx, int cy, float t) {
        long mined = ClientOreCache.getTotalMined();
        MiningMastery rank = MiningMastery.forBlocks(mined);
        MiningMastery next = rank.nextRank();
        float prog = rank.progressToNext(mined);

        ctx.drawTextWithShadow(textRenderer, "§7Your Current Mastery Rank:", x + 14, y + 22, 0xAAAAAA);
        ctx.drawTextWithShadow(textRenderer, rank.colorCode + "★ " + rank.title + " §8(" + NUM_FMT.format(mined) + " mined)",
                x + 14, y + 34, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "§eActive Bonus: §f" + rank.formattedBonusSummary(),
                x + 14, y + 48, 0xFFFFFF);

        int bx = x + 14;
        int by = y + 63;
        int bw = w - 28;
        ctx.fill(bx, by, bx + bw, by + 8, 0xAA080B14);
        ctx.fill(bx + 1, by + 1, bx + 1 + (int) ((bw - 2) * prog), by + 7, 0xFFD873FF);
        String nextTxt = next != null
                ? "§7Next: " + next.colorCode + next.title + " §7at §f" + NUM_FMT.format(next.requiredBlocks)
                : "§d§lMAX MASTERY REACHED!";
        ctx.drawTextWithShadow(textRenderer, nextTxt, x + 14, y + 75, 0xFFFFFF);
    }

    private void renderPonderCaves(DrawContext ctx, int x, int y, int w, int h, int cx, int cy, float t) {
        ItemConvertible[] caveIcons = {
                ModBlocks.CRYO_MONARCH, ModBlocks.GEODE_LEVIATHAN,
                ModBlocks.CHROMATIC_NEXUS, ModBlocks.SOVEREIGN_AURORA
        };
        String[] labels = {"§bFrozen", "§dGeode", "§5Prismatic", "§6Gilded"};
        int active = ((int) (t * 1.2f)) % 4;
        for (int i = 0; i < 4; i++) {
            int bx = x + 12 + i * 62;
            int by = y + 24;
            int bg = (i == active) ? 0x66335588 : 0x33182233;
            ctx.fill(bx, by, bx + 56, by + 52, bg);
            if (i == active) drawBorder(ctx, bx, by, 56, 52, 0xFF66DDFF);
            ctx.drawItem(new ItemStack(caveIcons[i]), bx + 20, by + 10);
            ctx.drawCenteredTextWithShadow(textRenderer, labels[i], bx + 28, by + 34, 0xFFFFFF);
        }
    }

    private void renderPonderGears(DrawContext ctx, int x, int y, int w, int h, int cx, int cy, float t) {
        ItemConvertible[] gears = {
                ModItems.SPEED_COIL, ModItems.GRAVITY_COIL, ModItems.MAGNET_CORE,
                ModItems.VARIANT_CHARM, ModItems.CAVE_COIL, ModItems.ORE_RADAR
        };
        for (int i = 0; i < gears.length; i++) {
            double ang = t * 1.1 + i * (Math.PI * 2.0 / gears.length);
            int gx = cx + (int) Math.round(Math.cos(ang) * 76.0) - 8;
            int gy = cy + (int) Math.round(Math.sin(ang) * 24.0) - 8;
            ctx.drawItem(new ItemStack(gears[i]), gx, gy);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "§6Hotbar / Offhand", cx, cy - 5, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "§7Passive Synergy", cx, cy + 5, 0xAAAAAA);
    }

    private void renderPonderEventsExotic(DrawContext ctx, int x, int y, int w, int h, int cx, int cy, float t) {
        // Simulated 10s top-center spawn banner
        ctx.fill(x + 18, y + 20, x + w - 18, y + 40, 0xDD1A0D28);
        drawBorder(ctx, x + 18, y + 20, w - 36, 20, 0xFFFF55AA);
        ctx.drawCenteredTextWithShadow(textRenderer, "§d§l§oA chill goes down your spine...", cx, y + 26, 0xFFFFFF);

        int bob = (int) Math.round(Math.sin(t * 3.0) * 2.0);
        ctx.drawItem(new ItemStack(ModBlocks.EVENT_HORIZON), cx - 44, y + 50 + bob);
        ctx.drawItem(new ItemStack(ModBlocks.TERRANOVA_ZENITH), cx - 8, y + 50 - bob);
        ctx.drawItem(new ItemStack(ModBlocks.ZENITH_CORE), cx + 28, y + 50 + bob);
        ctx.drawCenteredTextWithShadow(textRenderer, "§a🛡 Protected from Pickaxe AoE & Bombs", cx, y + 73, 0xFFFFFF);
    }

    private void renderPonderControls(DrawContext ctx, int x, int y, int w, int h, int cx, int cy, float t) {
        String[] keys = {"G", "P", "K", "H"};
        String[] desc = {"Menu", "Portal", "Guide", "HUD"};
        int pulse = ((int) (t * 1.6f)) % 4;
        for (int i = 0; i < 4; i++) {
            int kx = x + 22 + i * 58;
            int ky = y + 28;
            ctx.fill(kx, ky, kx + 42, ky + 32, i == pulse ? 0x99D4A84E : 0x881A2233);
            drawBorder(ctx, kx, ky, 42, 32, i == pulse ? 0xFFFFEE88 : 0xFF6688AA);
            ctx.drawCenteredTextWithShadow(textRenderer, "§l[" + keys[i] + "]", kx + 21, ky + 11, 0xFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, "§7" + desc[i], kx + 21, ky + 37, 0xCCCCCC);
        }
    }

    private void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
