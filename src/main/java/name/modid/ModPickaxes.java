package name.modid;

import net.minecraft.item.Item;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 14-Tier Dual-World Pickaxe Progression (T0 -> T13) weaving together
 * World 1 • Natura and Subworld 1 • Luna Refuge, plus the Creative Luck Pickaxe.
 */
public class ModPickaxes {

    public record RecipeIngredient(String oreId, OreVariant variant, long amount) {
        public String storageKey() {
            return variant.storageKey(oreId);
        }
    }

    public record PickaxeRecipe(
            String pickaxeId,
            String displayName,
            LunaPickaxe pickaxe,
            List<RecipeIngredient> ingredients
    ) {
    }

    private static ToolMaterial createMaterial(float miningSpeed) {
        return new ToolMaterial() {
            @Override public int getDurability() { return 0; }
            @Override public float getMiningSpeedMultiplier() { return miningSpeed; }
            @Override public float getAttackDamage() { return 2.0f; }
            @Override public int getMiningLevel() { return 4; }
            @Override public int getEnchantability() { return 15; }
            @Override public Ingredient getRepairIngredient() {
                return Ingredient.ofItems(ModBlocks.GARNET.asItem());
            }
        };
    }

    // Tier 0 — Starter
    public static final LunaPickaxe DEFAULT_PICKAXE = new LunaPickaxe(
            "default_pickaxe", 0, createMaterial(10.0f), 1, -2.8f,
            new Item.Settings(),
            1.0f, 1.0f, 1.0f,
            0, 0.0f, "None"
    );

    // Tier 1 — Natura Early (Stone / Basalt)
    public static final LunaPickaxe VERDANT_PICK = new LunaPickaxe(
            "verdant_pick", 1, createMaterial(11.5f), 1, -2.8f,
            new Item.Settings(),
            1.15f, 1.1f, 1.05f,
            8, 1 / 26f, "3x1 Horizontal Slice"
    );

    // Tier 2 — Luna Early (Moon Stone)
    public static final LunaPickaxe LUNAR_CARVER = new LunaPickaxe(
            "lunar_carver", 2, createMaterial(13.0f), 1, -2.8f,
            new Item.Settings(),
            1.35f, 1.25f, 1.12f,
            5, 1 / 24f, "Crescent Moon Arc"
    );

    // Tier 3 — Natura Mid-Early (Basalt / Granite)
    public static final LunaPickaxe BASALT_CRUSHER = new LunaPickaxe(
            "basalt_crusher", 3, createMaterial(15.0f), 1, -2.75f,
            new Item.Settings(),
            1.6f, 1.45f, 1.2f,
            9, 1 / 22f, "Forward Cone Blast"
    );

    // Tier 4 — Luna Mid-Early (Moon Stone)
    public static final LunaPickaxe NOSTALGIC_AXE = new LunaPickaxe(
            "nostalgic_axe", 4, createMaterial(17.0f), 1, -2.75f,
            new Item.Settings(),
            1.9f, 1.7f, 1.3f,
            1, 1 / 20f, "Sideways Twin Cones"
    );

    // Tier 5 — Natura Mid (Granite / Diorite)
    public static final LunaPickaxe JADE_EXCAVATOR = new LunaPickaxe(
            "jade_excavator", 5, createMaterial(19.5f), 2, -2.7f,
            new Item.Settings(),
            2.3f, 2.0f, 1.42f,
            10, 1 / 19f, "Diamond Octahedron (r=3)"
    );

    // Tier 6 — Luna Mid (Moon Mantle)
    public static final LunaPickaxe NILAXE = new LunaPickaxe(
            "nilaxe", 6, createMaterial(22.0f), 2, -2.65f,
            new Item.Settings(),
            2.8f, 2.4f, 1.58f,
            2, 1 / 18f, "8-Way Energy Rays (6m)"
    );

    // Tier 7 — Natura Deep (Obsidian)
    public static final LunaPickaxe OBSIDIAN_REAVER = new LunaPickaxe(
            "obsidian_reaver", 7, createMaterial(25.0f), 2, -2.6f,
            new Item.Settings(),
            3.5f, 2.9f, 1.78f,
            11, 1 / 17f, "Twin 3D X-Cross Cleave"
    );

    // Tier 8 — Luna Frozen / Mantle (2 Abilities!)
    public static final LunaPickaxe FROSTBITE_MAUL = new LunaPickaxe(
            "frostbite_maul", 8, createMaterial(29.0f), 2, -2.55f,
            new Item.Settings(),
            5.2f, 4.0f, 2.15f,
            6, new int[]{5}, 1 / 16f, "Ice Ring Nova + Crescent Arc (2)"
    );

    // Tier 9 — Natura Deep (Marble / Mantle — 2 Abilities!)
    public static final LunaPickaxe MARBLE_SOVEREIGN = new LunaPickaxe(
            "marble_sovereign", 9, createMaterial(34.0f), 3, -2.5f,
            new Item.Settings(),
            6.8f, 5.0f, 2.5f,
            3, new int[]{9}, 1 / 15f, "Twin Pillars + Forward Cone (2)"
    );

    // Tier 10 — Luna Deep (Moon Core — 2 Abilities!)
    public static final LunaPickaxe CELESTIAL_STRIKER = new LunaPickaxe(
            "celestial_striker", 10, createMaterial(39.0f), 3, -2.45f,
            new Item.Settings(),
            9.0f, 6.2f, 2.9f,
            4, new int[]{2}, 1 / 14f, "Sky-Burst Orbs + 8-Way Rays (2)"
    );

    // Tier 11 — Luna Abyss (Rocc — 2 Abilities!)
    public static final LunaPickaxe SINGULARITY_BREAKER = new LunaPickaxe(
            "singularity_breaker", 11, createMaterial(45.0f), 3, -2.35f,
            new Item.Settings(),
            12.0f, 7.6f, 3.35f,
            7, new int[]{11}, 1 / 13f, "Double Spiral + 3D X-Cross (2)"
    );

    // Tier 12 — Natura Core Endgame (3 Abilities!)
    public static final LunaPickaxe GAIA_WORLDBREAKER = new LunaPickaxe(
            "gaia_worldbreaker", 12, createMaterial(52.0f), 4, -2.25f,
            new Item.Settings(),
            16.0f, 9.5f, 3.85f,
            12, new int[]{1, 10}, 1 / 12f, "World Roots + Twin Cones + Diamond (3)"
    );

    // Tier 13 — Ultimate Dual-World Endgame (3 Abilities!)
    public static final LunaPickaxe ZENITH_ANNIHILATOR = new LunaPickaxe(
            "zenith_annihilator", 13, createMaterial(62.0f), 4, -2.15f,
            new Item.Settings(),
            22.0f, 12.0f, 4.4f,
            13, new int[]{7, 6}, 1 / 11f, "Cosmic Orbs + Spiral + Ring Nova (3)"
    );

    // Creative-only ultra-luck pickaxe (NOT craftable, NO AoE ability, NO cave spawning)
    public static final LunaPickaxe CREATIVE_PICKAXE = new LunaPickaxe(
            "creative_pickaxe", 99, createMaterial(28.0f), 4, -2.0f,
            new Item.Settings(),
            500_000.0f, 250_000.0f, 0.0f,
            0, 0.0f, "None (Creative Only — No Caves)"
    );

    private static final Map<String, PickaxeRecipe> RECIPES = new LinkedHashMap<>();

    public static void registerPickaxes() {
        register("default_pickaxe", DEFAULT_PICKAXE);
        register("verdant_pick", VERDANT_PICK);
        register("lunar_carver", LUNAR_CARVER);
        register("basalt_crusher", BASALT_CRUSHER);
        register("nostalgic_axe", NOSTALGIC_AXE);
        register("jade_excavator", JADE_EXCAVATOR);
        register("nilaxe", NILAXE);
        register("obsidian_reaver", OBSIDIAN_REAVER);
        register("frostbite_maul", FROSTBITE_MAUL);
        register("marble_sovereign", MARBLE_SOVEREIGN);
        register("celestial_striker", CELESTIAL_STRIKER);
        register("singularity_breaker", SINGULARITY_BREAKER);
        register("gaia_worldbreaker", GAIA_WORLDBREAKER);
        register("zenith_annihilator", ZENITH_ANNIHILATOR);
        register("creative_pickaxe", CREATIVE_PICKAXE);

        RECIPES.clear();

        // T0: Starter
        addRecipe("default_pickaxe", "Default Pickaxe", DEFAULT_PICKAXE, List.of(
                new RecipeIngredient("moon_stone", OreVariant.NORMAL, 25)
        ));

        // T1: Natura Stone
        addRecipe("verdant_pick", "Verdant Pick", VERDANT_PICK, List.of(
                new RecipeIngredient("natura_stone", OreVariant.NORMAL, 180),
                new RecipeIngredient("copper_quartz", OreVariant.NORMAL, 45),
                new RecipeIngredient("amber_shard", OreVariant.NORMAL, 25),
                new RecipeIngredient("moss_agate", OreVariant.NORMAL, 10)
        ));

        // T2: Luna Moon Stone
        addRecipe("lunar_carver", "Lunar Carver", LUNAR_CARVER, List.of(
                new RecipeIngredient("moon_stone", OreVariant.NORMAL, 350),
                new RecipeIngredient("garnet", OreVariant.NORMAL, 75),
                new RecipeIngredient("lunarite", OreVariant.NORMAL, 45),
                new RecipeIngredient("moon_iron", OreVariant.NORMAL, 20),
                new RecipeIngredient("selenite", OreVariant.NORMAL, 8)
        ));

        // T3: Natura Basalt / Granite
        addRecipe("basalt_crusher", "Basalt Crusher", BASALT_CRUSHER, List.of(
                new RecipeIngredient("natura_basalt", OreVariant.NORMAL, 550),
                new RecipeIngredient("basalt_ruby", OreVariant.NORMAL, 48),
                new RecipeIngredient("emerald_vein", OreVariant.NORMAL, 24),
                new RecipeIngredient("cinder_topaz", OreVariant.NORMAL, 12),
                new RecipeIngredient("amber_shard", OreVariant.IONIZED, 1)
        ));

        // T4: Luna Moon Stone Deep
        addRecipe("nostalgic_axe", "Nostalgic Axe", NOSTALGIC_AXE, List.of(
                new RecipeIngredient("moon_stone", OreVariant.NORMAL, 900),
                new RecipeIngredient("selenite", OreVariant.NORMAL, 36),
                new RecipeIngredient("crater_opal", OreVariant.NORMAL, 16),
                new RecipeIngredient("starlight_quartz", OreVariant.NORMAL, 6),
                new RecipeIngredient("moonbeam_crystal", OreVariant.NORMAL, 2)
        ));

        // T5: Natura Granite / Diorite
        addRecipe("jade_excavator", "Jade Excavator", JADE_EXCAVATOR, List.of(
                new RecipeIngredient("natura_granite", OreVariant.NORMAL, 1_100),
                new RecipeIngredient("rose_beryl", OreVariant.NORMAL, 40),
                new RecipeIngredient("jade_lotus", OreVariant.NORMAL, 20),
                new RecipeIngredient("granite_garnet", OreVariant.NORMAL, 8),
                new RecipeIngredient("ivory_opal", OreVariant.NORMAL, 12),
                new RecipeIngredient("copper_quartz", OreVariant.IONIZED, 2)
        ));

        // T6: Luna Mantle
        addRecipe("nilaxe", "Nilaxe", NILAXE, List.of(
                new RecipeIngredient("moon_mantle", OreVariant.NORMAL, 1_500),
                new RecipeIngredient("moon_quartz", OreVariant.NORMAL, 65),
                new RecipeIngredient("cobalt_dust", OreVariant.NORMAL, 35),
                new RecipeIngredient("celestium", OreVariant.NORMAL, 20),
                new RecipeIngredient("eclipse_shard", OreVariant.NORMAL, 8),
                new RecipeIngredient("geode_crystal", OreVariant.NORMAL, 10)
        ));

        // T7: Natura Obsidian
        addRecipe("obsidian_reaver", "Obsidian Reaver", OBSIDIAN_REAVER, List.of(
                new RecipeIngredient("natura_obsidian", OreVariant.NORMAL, 1_900),
                new RecipeIngredient("amethyst_obsidian", OreVariant.NORMAL, 32),
                new RecipeIngredient("obsidian_heart", OreVariant.NORMAL, 14),
                new RecipeIngredient("alabaster_star", OreVariant.NORMAL, 6),
                new RecipeIngredient("abyssal_amethyst", OreVariant.NORMAL, 3),
                new RecipeIngredient("basalt_ruby", OreVariant.IONIZED, 2)
        ));

        // T8: Luna Frozen / Mantle
        addRecipe("frostbite_maul", "Frostbite Maul", FROSTBITE_MAUL, List.of(
                new RecipeIngredient("frozen_ice", OreVariant.NORMAL, 600),
                new RecipeIngredient("frostbite", OreVariant.NORMAL, 28),
                new RecipeIngredient("eclipse_shard", OreVariant.NORMAL, 16),
                new RecipeIngredient("solaris", OreVariant.NORMAL, 6),
                new RecipeIngredient("lunar_amethyst", OreVariant.NORMAL, 4),
                new RecipeIngredient("glacier_heart", OreVariant.NORMAL, 2)
        ));

        // T9: Natura Marble / Mantle
        addRecipe("marble_sovereign", "Marble Sovereign", MARBLE_SOVEREIGN, List.of(
                new RecipeIngredient("natura_marble", OreVariant.NORMAL, 2_400),
                new RecipeIngredient("golden_marble", OreVariant.NORMAL, 22),
                new RecipeIngredient("marble_seraph", OreVariant.NORMAL, 8),
                new RecipeIngredient("magma_titan", OreVariant.NORMAL, 5),
                new RecipeIngredient("verdant_crown", OreVariant.NORMAL, 1),
                new RecipeIngredient("emerald_vein", OreVariant.IONIZED, 3)
        ));

        // T10: Luna Core
        addRecipe("celestial_striker", "Celestial Striker", CELESTIAL_STRIKER, List.of(
                new RecipeIngredient("moon_core", OreVariant.NORMAL, 2_800),
                new RecipeIngredient("magma_crystal", OreVariant.NORMAL, 65),
                new RecipeIngredient("pyroclast", OreVariant.NORMAL, 28),
                new RecipeIngredient("aetherium", OreVariant.NORMAL, 10),
                new RecipeIngredient("nebulite", OreVariant.NORMAL, 6),
                new RecipeIngredient("solar_flare", OreVariant.NORMAL, 1),
                new RecipeIngredient("garnet", OreVariant.IONIZED, 5)
        ));

        // T11: Luna Rocc
        addRecipe("singularity_breaker", "Singularity Breaker", SINGULARITY_BREAKER, List.of(
                new RecipeIngredient("rocc", OreVariant.NORMAL, 4_000),
                new RecipeIngredient("dark_rocc_gem", OreVariant.NORMAL, 55),
                new RecipeIngredient("abyssal_shard", OreVariant.NORMAL, 22),
                new RecipeIngredient("void_opal", OreVariant.NORMAL, 8),
                new RecipeIngredient("ultranium", OreVariant.NORMAL, 2),
                new RecipeIngredient("twilight_opal", OreVariant.NORMAL, 2),
                new RecipeIngredient("chroma_shard", OreVariant.NORMAL, 10),
                new RecipeIngredient("celestium", OreVariant.IONIZED, 3)
        ));

        // T12: Natura Core Endgame
        addRecipe("gaia_worldbreaker", "Gaia Worldbreaker", GAIA_WORLDBREAKER, List.of(
                new RecipeIngredient("natura_outer_core", OreVariant.NORMAL, 5_000),
                new RecipeIngredient("verdant_crown", OreVariant.NORMAL, 2),
                new RecipeIngredient("crimson_lotus", OreVariant.NORMAL, 2),
                new RecipeIngredient("sylvan_prism", OreVariant.NORMAL, 1),
                new RecipeIngredient("olympian_crown", OreVariant.NORMAL, 1),
                new RecipeIngredient("volcanic_halo", OreVariant.NORMAL, 1),
                new RecipeIngredient("seraphic_spire", OreVariant.NORMAL, 1),
                new RecipeIngredient("jade_lotus", OreVariant.IONIZED, 3)
        ));

        // T13: Dual-World Ultimate Endgame
        addRecipe("zenith_annihilator", "Zenith Annihilator", ZENITH_ANNIHILATOR, List.of(
                new RecipeIngredient("rocc", OreVariant.NORMAL, 6_500),
                new RecipeIngredient("natura_inner_core", OreVariant.NORMAL, 6_500),
                new RecipeIngredient("chrono_crystal", OreVariant.NORMAL, 2),
                new RecipeIngredient("astral_prism", OreVariant.NORMAL, 2),
                new RecipeIngredient("prismara", OreVariant.NORMAL, 2),
                new RecipeIngredient("gilded_relic", OreVariant.NORMAL, 2),
                new RecipeIngredient("lunaris", OreVariant.NORMAL, 1),
                new RecipeIngredient("singularity", OreVariant.NORMAL, 1)
        ));
    }

    private static void register(String id, LunaPickaxe pickaxe) {
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, id), pickaxe);
    }

    private static void addRecipe(String id, String name, LunaPickaxe pickaxe, List<RecipeIngredient> ingredients) {
        RECIPES.put(id, new PickaxeRecipe(id, name, pickaxe, ingredients));
    }

    public static PickaxeRecipe getRecipe(String pickaxeId) {
        return RECIPES.get(pickaxeId);
    }

    public static Collection<PickaxeRecipe> getAllRecipes() {
        return Collections.unmodifiableCollection(RECIPES.values());
    }
}
