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

    public static final LunaPickaxe DEFAULT_PICKAXE = new LunaPickaxe(
            "default_pickaxe", 0, createMaterial(10.0f), 1, -2.8f,
            new Item.Settings(),
            1.0f, 1.0f, 1.0f,
            0, 0.0f, "None"
    );

    public static final LunaPickaxe LUNAR_CARVER = new LunaPickaxe(
            "lunar_carver", 1, createMaterial(12.5f), 1, -2.8f,
            new Item.Settings(),
            1.4f, 1.2f, 1.1f,
            5, 1 / 28f, "3x3 Cross Slash"
    );

    public static final LunaPickaxe NOSTALGIC_AXE = new LunaPickaxe(
            "nostalgic_axe", 2, createMaterial(15.0f), 1, -2.8f,
            new Item.Settings(),
            2.0f, 1.6f, 1.25f,
            1, 1 / 25f, "3x3x3 Cube Blast"
    );

    public static final LunaPickaxe NILAXE = new LunaPickaxe(
            "nilaxe", 3, createMaterial(18.5f), 1, -2.7f,
            new Item.Settings(),
            3.2f, 2.4f, 1.6f,
            2, 1 / 20f, "8-Way Energy Rays"
    );

    public static final LunaPickaxe FROSTBITE_MAUL = new LunaPickaxe(
            "frostbite_maul", 4, createMaterial(22.0f), 2, -2.6f,
            new Item.Settings(),
            5.0f, 3.6f, 2.1f,
            6, 1 / 18f, "Ice Ring Nova (r=3)"
    );

    public static final LunaPickaxe CELESTIAL_STRIKER = new LunaPickaxe(
            "celestial_striker", 5, createMaterial(26.0f), 2, -2.5f,
            new Item.Settings(),
            7.5f, 5.0f, 2.8f,
            3, 1 / 16f, "Vertical Light Pillar (3x14x3)"
    );

    public static final LunaPickaxe SINGULARITY_BREAKER = new LunaPickaxe(
            "singularity_breaker", 6, createMaterial(32.0f), 3, -2.4f,
            new Item.Settings(),
            12.0f, 7.5f, 3.8f,
            4, 1 / 14f, "Void Implosion Sphere (r=4)"
    );

    public static final LunaPickaxe ZENITH_ANNIHILATOR = new LunaPickaxe(
            "zenith_annihilator", 7, createMaterial(42.0f), 4, -2.2f,
            new Item.Settings(),
            20.0f, 12.0f, 5.5f,
            7, 1 / 12f, "Cosmic Supernova Sphere (r=5)"
    );

    // Creative-only ultra-luck pickaxe (NOT craftable, NO AoE ability) for inspecting rare ores
    public static final LunaPickaxe CREATIVE_PICKAXE = new LunaPickaxe(
            "creative_pickaxe", 99, createMaterial(28.0f), 4, -2.0f,
            new Item.Settings(),
            500_000.0f, 250_000.0f, 50.0f,
            0, 0.0f, "None (Creative Only)"
    );

    private static final Map<String, PickaxeRecipe> RECIPES = new LinkedHashMap<>();

    public static void registerPickaxes() {
        register("default_pickaxe", DEFAULT_PICKAXE);
        register("lunar_carver", LUNAR_CARVER);
        register("nostalgic_axe", NOSTALGIC_AXE);
        register("nilaxe", NILAXE);
        register("frostbite_maul", FROSTBITE_MAUL);
        register("celestial_striker", CELESTIAL_STRIKER);
        register("singularity_breaker", SINGULARITY_BREAKER);
        register("zenith_annihilator", ZENITH_ANNIHILATOR);
        register("creative_pickaxe", CREATIVE_PICKAXE);

        RECIPES.clear();
        addRecipe("default_pickaxe", "Default Pickaxe", DEFAULT_PICKAXE, List.of(
                new RecipeIngredient("moon_stone", OreVariant.NORMAL, 15)
        ));
        addRecipe("lunar_carver", "Lunar Carver", LUNAR_CARVER, List.of(
                new RecipeIngredient("moon_stone", OreVariant.NORMAL, 160),
                new RecipeIngredient("garnet", OreVariant.NORMAL, 35),
                new RecipeIngredient("lunarite", OreVariant.NORMAL, 20),
                new RecipeIngredient("moon_iron", OreVariant.NORMAL, 8)
        ));
        addRecipe("nostalgic_axe", "Nostalgic Axe", NOSTALGIC_AXE, List.of(
                new RecipeIngredient("moon_stone", OreVariant.NORMAL, 450),
                new RecipeIngredient("selenite", OreVariant.NORMAL, 16),
                new RecipeIngredient("crater_opal", OreVariant.NORMAL, 6),
                new RecipeIngredient("starlight_quartz", OreVariant.NORMAL, 2)
        ));
        addRecipe("nilaxe", "Nilaxe", NILAXE, List.of(
                new RecipeIngredient("moon_mantle", OreVariant.NORMAL, 600),
                new RecipeIngredient("moon_quartz", OreVariant.NORMAL, 25),
                new RecipeIngredient("cobalt_dust", OreVariant.NORMAL, 14),
                new RecipeIngredient("celestium", OreVariant.NORMAL, 8),
                new RecipeIngredient("geode_crystal", OreVariant.NORMAL, 4)
        ));
        addRecipe("frostbite_maul", "Frostbite Maul", FROSTBITE_MAUL, List.of(
                new RecipeIngredient("frozen_ice", OreVariant.NORMAL, 220),
                new RecipeIngredient("frostbite", OreVariant.NORMAL, 8),
                new RecipeIngredient("eclipse_shard", OreVariant.NORMAL, 4),
                new RecipeIngredient("solaris", OreVariant.NORMAL, 2)
        ));
        addRecipe("celestial_striker", "Celestial Striker", CELESTIAL_STRIKER, List.of(
                new RecipeIngredient("moon_core", OreVariant.NORMAL, 900),
                new RecipeIngredient("magma_crystal", OreVariant.NORMAL, 25),
                new RecipeIngredient("pyroclast", OreVariant.NORMAL, 10),
                new RecipeIngredient("aetherium", OreVariant.NORMAL, 4),
                new RecipeIngredient("nebulite", OreVariant.NORMAL, 2),
                new RecipeIngredient("glacier_heart", OreVariant.NORMAL, 1),
                new RecipeIngredient("garnet", OreVariant.IONIZED, 2)
        ));
        addRecipe("singularity_breaker", "Singularity Breaker", SINGULARITY_BREAKER, List.of(
                new RecipeIngredient("rocc", OreVariant.NORMAL, 1_400),
                new RecipeIngredient("dark_rocc_gem", OreVariant.NORMAL, 20),
                new RecipeIngredient("abyssal_shard", OreVariant.NORMAL, 8),
                new RecipeIngredient("void_opal", OreVariant.NORMAL, 3),
                new RecipeIngredient("ultranium", OreVariant.NORMAL, 1),
                new RecipeIngredient("chroma_shard", OreVariant.NORMAL, 3),
                new RecipeIngredient("celestium", OreVariant.IONIZED, 1)
        ));
        addRecipe("zenith_annihilator", "Zenith Annihilator", ZENITH_ANNIHILATOR, List.of(
                new RecipeIngredient("rocc", OreVariant.NORMAL, 3_000),
                new RecipeIngredient("chrono_crystal", OreVariant.NORMAL, 1),
                new RecipeIngredient("astral_prism", OreVariant.NORMAL, 1),
                new RecipeIngredient("prismara", OreVariant.NORMAL, 1),
                new RecipeIngredient("gilded_relic", OreVariant.NORMAL, 1),
                new RecipeIngredient("lunaris", OreVariant.NORMAL, 1),
                new RecipeIngredient("aetherium", OreVariant.IONIZED, 1)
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