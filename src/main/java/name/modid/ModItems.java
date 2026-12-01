package name.modid;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModItems {

    public record CraftableItemRecipe(
            String id,
            String displayName,
            String description,
            Item item,
            int outputCount,
            List<ModPickaxes.RecipeIngredient> ingredients
    ) {
    }

    public static final Item TEXT_ITEM = new Item(new Item.Settings());
    public static final Item GUIDEBOOK = new ItemGuidebook(new Item.Settings().maxCount(1));
    public static final Item REX_PORTAL = new ItemTeleport(new Item.Settings().maxCount(1));
    public static final Item SURFACE_RECALL = new ItemSurfaceRecall(new Item.Settings().maxCount(16));
    public static final Item DEPTH_WARP = new ItemDepthWarp(new Item.Settings().maxCount(16));
    public static final Item CLUSTER_BOMB = new ItemClusterBomb(new Item.Settings().maxCount(16));
    public static final Item HYPERNOVA_BOMB = new ItemHypernovaBomb(new Item.Settings().maxCount(8));
    public static final Item CAVE_LOCATOR = new ItemCaveLocator(new Item.Settings().maxCount(16));
    public static final Item LUCK_ELIXIR = new ItemLuckElixir(new Item.Settings().maxCount(16));
    public static final Item EVENT_CATALYST = new ItemEventCatalyst(new Item.Settings().maxCount(8));
    public static final Item SPEED_COIL = new ItemGear(new Item.Settings().maxCount(1),
            "§eOffhand Passive: §fGrants §bSpeed II §f& §eHaste I", "§7Equip in Left Hand (Offhand) — 1 passive gear active.");
    public static final Item GRAVITY_COIL = new ItemGear(new Item.Settings().maxCount(1),
            "§bOffhand Passive: §fGrants §aJump Boost III", "§7Equip in Left Hand (Offhand) — 1 passive gear active.");
    public static final Item ORE_RADAR = new ItemOreRadar(new Item.Settings().maxCount(1));
    public static final Item MAGNET_CORE = new ItemGear(new Item.Settings().maxCount(1),
            "§dOffhand Passive: §f+25% Layer & Variant Luck!", "§7Equip in Left Hand (Offhand) — 1 passive gear active.");
    public static final Item VARIANT_CHARM = new ItemGear(new Item.Settings().maxCount(1),
            "§bOffhand Passive: §f+50% Ionized & Spectral Luck!", "§7Equip in Left Hand (Offhand) — 1 passive gear active.");
    public static final Item CAVE_COIL = new ItemGear(new Item.Settings().maxCount(1),
            "§6Offhand Passive: §f+40% Caves & +35% Cave Ore Luck!", "§7Equip in Left Hand (Offhand) — 1 passive gear active.");
    public static final Item OVERCLOCK_CORE = new ItemGear(new Item.Settings().maxCount(1),
            "§cOffhand Passive: §fHaste II & +35% Pickaxe AoE Proc Rate!", "§7Equip in Left Hand (Offhand) — 1 passive gear active.");
    public static final Item ORE_TRANSMUTER = new ItemOreTransmuter(new Item.Settings().maxCount(16));

    private static final Map<String, CraftableItemRecipe> ITEM_RECIPES = new LinkedHashMap<>();

    public static void registerItems() {
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "text_item"), TEXT_ITEM);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "guidebook"), GUIDEBOOK);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "rex_portal"), REX_PORTAL);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "surface_recall"), SURFACE_RECALL);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "layer_warp_beacon"), DEPTH_WARP);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "cluster_bomb"), CLUSTER_BOMB);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "mega_cluster_bomb"), HYPERNOVA_BOMB);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "cave_locator"), CAVE_LOCATOR);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "luck_elixir"), LUCK_ELIXIR);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "event_catalyst"), EVENT_CATALYST);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "speed_coil"), SPEED_COIL);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "gravity_coil"), GRAVITY_COIL);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "ore_radar"), ORE_RADAR);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "magnet_core"), MAGNET_CORE);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "variant_charm"), VARIANT_CHARM);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "cave_coil"), CAVE_COIL);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "overclock_core"), OVERCLOCK_CORE);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "ore_transmuter"), ORE_TRANSMUTER);

        registerCraftableRecipes();
    }

    private static void registerCraftableRecipes() {
        ITEM_RECIPES.clear();

        // 1. Easy utility craft: Surface Recall
        addRecipe(new CraftableItemRecipe(
                "surface_recall",
                "Surface Recall",
                "Teleports you instantly back to the Luna Refuge surface.",
                SURFACE_RECALL,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("moon_stone", OreVariant.NORMAL, 25),
                        new ModPickaxes.RecipeIngredient("garnet", OreVariant.NORMAL, 10),
                        new ModPickaxes.RecipeIngredient("lunarite", OreVariant.NORMAL, 6),
                        new ModPickaxes.RecipeIngredient("selenite", OreVariant.NORMAL, 2)
                )
        ));

        // 2. Cluster Bomb: blasts an r=4 sphere ahead while protecting Exotic+ ores
        addRecipe(new CraftableItemRecipe(
                "cluster_bomb",
                "Cluster Bomb",
                "Blasts an r=4 sphere ahead of you. Exotic+ ores stay 100% protected!",
                CLUSTER_BOMB,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("moon_iron", OreVariant.NORMAL, 12),
                        new ModPickaxes.RecipeIngredient("cobalt_dust", OreVariant.NORMAL, 8),
                        new ModPickaxes.RecipeIngredient("magma_crystal", OreVariant.NORMAL, 6),
                        new ModPickaxes.RecipeIngredient("crater_opal", OreVariant.NORMAL, 4)
                )
        ));

        // 3. Cave Locator: carves a random themed cave ahead of you
        addRecipe(new CraftableItemRecipe(
                "cave_locator",
                "Cave Locator",
                "Uncovers a random themed cave ahead of you with boosted Cave Type Luck.",
                CAVE_LOCATOR,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("celestium", OreVariant.NORMAL, 8),
                        new ModPickaxes.RecipeIngredient("pyroclast", OreVariant.NORMAL, 6),
                        new ModPickaxes.RecipeIngredient("starlight_quartz", OreVariant.NORMAL, 4),
                        new ModPickaxes.RecipeIngredient("dark_rocc_gem", OreVariant.NORMAL, 6)
                )
        ));

        // 4. Cosmic Luck Elixir: x2.0 Layer & Cave Ore Luck for 3 minutes
        addRecipe(new CraftableItemRecipe(
                "luck_elixir",
                "Cosmic Luck Elixir",
                "Grants x2.0 personal Layer & Cave Ore Luck for 3 minutes (stacks up to 10m).",
                LUCK_ELIXIR,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("moonbeam_crystal", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("aetherium", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("void_crystal", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("crimson_quartz", OreVariant.NORMAL, 8)
                )
        ));

        // 5. Harder rare craft: Event Catalyst
        addRecipe(new CraftableItemRecipe(
                "event_catalyst",
                "Event Catalyst",
                "Triggers a random Server Event if none is currently active.",
                EVENT_CATALYST,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("ultranium", OreVariant.NORMAL, 1),
                        new ModPickaxes.RecipeIngredient("solaris", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("nebulite", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("void_opal", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("eclipse_shard", OreVariant.NORMAL, 12),
                        new ModPickaxes.RecipeIngredient("abyssal_shard", OreVariant.NORMAL, 12)
                )
        ));

        // 6. Depth Warp Core: jump straight down to the next layer
        addRecipe(new CraftableItemRecipe(
                "layer_warp_beacon",
                "Depth Warp Core",
                "Warps you directly down to the next deeper layer (carves safe chamber).",
                DEPTH_WARP,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("moon_mantle", OreVariant.NORMAL, 20),
                        new ModPickaxes.RecipeIngredient("moon_quartz", OreVariant.NORMAL, 10),
                        new ModPickaxes.RecipeIngredient("cobalt_dust", OreVariant.NORMAL, 6),
                        new ModPickaxes.RecipeIngredient("selenite", OreVariant.NORMAL, 4)
                )
        ));

        // 7. Hypernova Bomb: massive r=7 mining blast
        addRecipe(new CraftableItemRecipe(
                "mega_cluster_bomb",
                "Hypernova Bomb",
                "Blasts a massive r=7 sphere ahead while keeping Exotic+ ores 100% protected!",
                HYPERNOVA_BOMB,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("pyroclast", OreVariant.NORMAL, 10),
                        new ModPickaxes.RecipeIngredient("crimson_quartz", OreVariant.NORMAL, 8),
                        new ModPickaxes.RecipeIngredient("dark_rocc_gem", OreVariant.NORMAL, 10),
                        new ModPickaxes.RecipeIngredient("solaris", OreVariant.NORMAL, 1),
                        new ModPickaxes.RecipeIngredient("void_crystal", OreVariant.NORMAL, 1)
                )
        ));

        // 8. Passive Gear: Hyper Speed Coil
        addRecipe(new CraftableItemRecipe(
                "speed_coil",
                "Hyper Speed Coil",
                "[Offhand Gear] Equip in Left Hand for passive Speed II & Haste I.",
                SPEED_COIL,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("garnet", OreVariant.NORMAL, 40),
                        new ModPickaxes.RecipeIngredient("moon_iron", OreVariant.NORMAL, 25),
                        new ModPickaxes.RecipeIngredient("crater_opal", OreVariant.NORMAL, 8),
                        new ModPickaxes.RecipeIngredient("starlight_quartz", OreVariant.NORMAL, 4)
                )
        ));

        // 9. Passive Gear: Lunar Gravity Coil
        addRecipe(new CraftableItemRecipe(
                "gravity_coil",
                "Lunar Gravity Coil",
                "[Offhand Gear] Equip in Left Hand for passive Jump Boost III.",
                GRAVITY_COIL,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("lunarite", OreVariant.NORMAL, 35),
                        new ModPickaxes.RecipeIngredient("celestium", OreVariant.NORMAL, 12),
                        new ModPickaxes.RecipeIngredient("frostbite", OreVariant.NORMAL, 8),
                        new ModPickaxes.RecipeIngredient("geode_crystal", OreVariant.NORMAL, 6)
                )
        ));

        // 10. Active Reusable Gear: Exotic+ Ore Radar
        addRecipe(new CraftableItemRecipe(
                "ore_radar",
                "Exotic+ Ore Radar",
                "[Active Gear] Right-click to scan 24m for exposed Exotic+ ores with a trail.",
                ORE_RADAR,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("moonbeam_crystal", OreVariant.NORMAL, 3),
                        new ModPickaxes.RecipeIngredient("silver_eclipse", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("lunar_amethyst", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("chroma_shard", OreVariant.NORMAL, 6)
                )
        ));

        // 11. Passive Gear: Singularity Magnet
        addRecipe(new CraftableItemRecipe(
                "magnet_core",
                "Singularity Magnet",
                "[Offhand Gear] Equip in Left Hand for passive +25% Layer & Variant Luck!",
                MAGNET_CORE,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("twilight_opal", OreVariant.NORMAL, 1),
                        new ModPickaxes.RecipeIngredient("nebulite", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("void_opal", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("amethyst_core", OreVariant.NORMAL, 3)
                )
        ));

        // 12. Passive Gear: Astral Variant Charm
        addRecipe(new CraftableItemRecipe(
                "variant_charm",
                "Astral Variant Charm",
                "[Offhand Gear] Equip in Left Hand for passive +50% Ionized & Spectral Luck!",
                VARIANT_CHARM,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("jade_lotus", OreVariant.NORMAL, 10),
                        new ModPickaxes.RecipeIngredient("obsidian_heart", OreVariant.NORMAL, 4),
                        new ModPickaxes.RecipeIngredient("marble_seraph", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("garnet", OreVariant.IONIZED, 2)
                )
        ));

        // 13. Passive Gear: Cave Resonator Coil
        addRecipe(new CraftableItemRecipe(
                "cave_coil",
                "Cave Resonator Coil",
                "[Offhand Gear] Equip in Left Hand for +40% Cave Spawn Rate & +35% Cave Luck!",
                CAVE_COIL,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("basalt_ruby", OreVariant.NORMAL, 25),
                        new ModPickaxes.RecipeIngredient("cinder_topaz", OreVariant.NORMAL, 10),
                        new ModPickaxes.RecipeIngredient("geode_crystal", OreVariant.NORMAL, 8),
                        new ModPickaxes.RecipeIngredient("chroma_shard", OreVariant.NORMAL, 4)
                )
        ));

        // 14. Passive Gear: Overclock Core
        addRecipe(new CraftableItemRecipe(
                "overclock_core",
                "Overclock Core",
                "[Offhand Gear] Equip in Left Hand for Haste II & +35% Pickaxe AoE Proc Rate!",
                OVERCLOCK_CORE,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("pyroclast", OreVariant.NORMAL, 16),
                        new ModPickaxes.RecipeIngredient("obsidian_heart", OreVariant.NORMAL, 10),
                        new ModPickaxes.RecipeIngredient("aetherium", OreVariant.NORMAL, 4),
                        new ModPickaxes.RecipeIngredient("magma_titan", OreVariant.NORMAL, 2)
                )
        ));

        // 15. Active Consumable: Alchemical Ore Transmuter
        addRecipe(new CraftableItemRecipe(
                "ore_transmuter",
                "Ore Transmuter",
                "Right-click an exposed Common->Mythic ore for 35% Ionized or 15% Spectral!",
                ORE_TRANSMUTER,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("selenite", OreVariant.NORMAL, 12),
                        new ModPickaxes.RecipeIngredient("jade_lotus", OreVariant.NORMAL, 6),
                        new ModPickaxes.RecipeIngredient("amethyst_core", OreVariant.NORMAL, 2),
                        new ModPickaxes.RecipeIngredient("garnet", OreVariant.IONIZED, 1)
                )
        ));

        // 16. Utility: REx Ponder Guidebook
        addRecipe(new CraftableItemRecipe(
                "guidebook",
                "REx Ponder Guidebook",
                "Create-style interactive guidebook! (You can also press [K] anytime.)",
                GUIDEBOOK,
                1,
                List.of(
                        new ModPickaxes.RecipeIngredient("moon_stone", OreVariant.NORMAL, 5)
                )
        ));
    }

    private static void addRecipe(CraftableItemRecipe recipe) {
        ITEM_RECIPES.put(recipe.id(), recipe);
    }

    public static CraftableItemRecipe getCraftableRecipe(String id) {
        return ITEM_RECIPES.get(id);
    }

    public static Collection<CraftableItemRecipe> getAllCraftableRecipes() {
        return Collections.unmodifiableCollection(ITEM_RECIPES.values());
    }

    public static void registerItemGroup() {
        ItemGroup group = FabricItemGroup.builder()
                .icon(() -> new ItemStack(ModPickaxes.ZENITH_ANNIHILATOR))
                .displayName(Text.translatable("itemGroup.gregvregs_rng.main"))
                .entries((displayContext, entries) -> {
                    entries.add(GUIDEBOOK);
                    entries.add(REX_PORTAL);
                    entries.add(SURFACE_RECALL);
                    entries.add(DEPTH_WARP);
                    entries.add(CLUSTER_BOMB);
                    entries.add(HYPERNOVA_BOMB);
                    entries.add(CAVE_LOCATOR);
                    entries.add(LUCK_ELIXIR);
                    entries.add(EVENT_CATALYST);
                    entries.add(SPEED_COIL);
                    entries.add(GRAVITY_COIL);
                    entries.add(ORE_RADAR);
                    entries.add(MAGNET_CORE);
                    entries.add(VARIANT_CHARM);
                    entries.add(CAVE_COIL);
                    entries.add(OVERCLOCK_CORE);
                    entries.add(ORE_TRANSMUTER);
                    entries.add(ModPickaxes.DEFAULT_PICKAXE);
                    entries.add(ModPickaxes.VERDANT_PICK);
                    entries.add(ModPickaxes.LUNAR_CARVER);
                    entries.add(ModPickaxes.BASALT_CRUSHER);
                    entries.add(ModPickaxes.NOSTALGIC_AXE);
                    entries.add(ModPickaxes.JADE_EXCAVATOR);
                    entries.add(ModPickaxes.NILAXE);
                    entries.add(ModPickaxes.OBSIDIAN_REAVER);
                    entries.add(ModPickaxes.FROSTBITE_MAUL);
                    entries.add(ModPickaxes.MARBLE_SOVEREIGN);
                    entries.add(ModPickaxes.CELESTIAL_STRIKER);
                    entries.add(ModPickaxes.SINGULARITY_BREAKER);
                    entries.add(ModPickaxes.GAIA_WORLDBREAKER);
                    entries.add(ModPickaxes.ZENITH_ANNIHILATOR);
                    entries.add(ModPickaxes.CREATIVE_PICKAXE);
                    for (OreRegistry.OreDefinition ore : OreRegistry.getAll()) {
                        entries.add(ore.block());
                    }
                })
                .build();

        Registry.register(
                Registries.ITEM_GROUP,
                new Identifier(GregvregsRng.MOD_ID, "main"),
                group
        );
    }
}
