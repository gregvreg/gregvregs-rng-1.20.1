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
            "default_pickaxe", 0, createMaterial(11.0f), 1, -2.8f,
            new Item.Settings(),
            1.0f, 1.0f, 1.0f,
            0, 0.0f, "None"
    );

    public static final LunaPickaxe NOSTALGIC_AXE = new LunaPickaxe(
            "nostalgic_axe", 1, createMaterial(14.0f), 1, -2.8f,
            new Item.Settings(),
            1.5f, 1.3f, 1.1f,
            1, 1 / 25f, "3x3x3 Cube Blast"
    );

    public static final LunaPickaxe NILAXE = new LunaPickaxe(
            "nilaxe", 2, createMaterial(18.0f), 1, -2.8f,
            new Item.Settings(),
            2.5f, 2.0f, 1.4f,
            2, 1 / 20f, "8-Way Energy Rays"
    );

    public static final LunaPickaxe CELESTIAL_STRIKER = new LunaPickaxe(
            "celestial_striker", 3, createMaterial(24.0f), 2, -2.6f,
            new Item.Settings(),
            4.5f, 3.2f, 2.0f,
            3, 1 / 18f, "Vertical Light Pillar (3x14x3)"
    );

    public static final LunaPickaxe SINGULARITY_BREAKER = new LunaPickaxe(
            "singularity_breaker", 4, createMaterial(32.0f), 3, -2.4f,
            new Item.Settings(),
            8.0f, 5.5f, 3.0f,
            4, 1 / 15f, "Void Implosion Sphere (r=4)"
    );

    private static final Map<String, PickaxeRecipe> RECIPES = new LinkedHashMap<>();

    public static void registerPickaxes() {
        register("default_pickaxe", DEFAULT_PICKAXE);
        register("nostalgic_axe", NOSTALGIC_AXE);
        register("nilaxe", NILAXE);
        register("celestial_striker", CELESTIAL_STRIKER);
        register("singularity_breaker", SINGULARITY_BREAKER);

        RECIPES.clear();
        addRecipe("default_pickaxe", "Default Pickaxe", DEFAULT_PICKAXE, List.of(
                new RecipeIngredient("moon_stone", OreVariant.NORMAL, 10)
        ));
        addRecipe("nostalgic_axe", "Nostalgic Axe", NOSTALGIC_AXE, List.of(
                new RecipeIngredient("moon_stone", OreVariant.NORMAL, 80),
                new RecipeIngredient("garnet", OreVariant.NORMAL, 20),
                new RecipeIngredient("lunarite", OreVariant.NORMAL, 10),
                new RecipeIngredient("selenite", OreVariant.NORMAL, 3)
        ));
        addRecipe("nilaxe", "Nilaxe", NILAXE, List.of(
                new RecipeIngredient("moon_mantle", OreVariant.NORMAL, 150),
                new RecipeIngredient("moon_quartz", OreVariant.NORMAL, 12),
                new RecipeIngredient("celestium", OreVariant.NORMAL, 6),
                new RecipeIngredient("eclipse_shard", OreVariant.NORMAL, 2),
                new RecipeIngredient("geode_crystal", OreVariant.NORMAL, 2)
        ));
        addRecipe("celestial_striker", "Celestial Striker", CELESTIAL_STRIKER, List.of(
                new RecipeIngredient("moon_core", OreVariant.NORMAL, 250),
                new RecipeIngredient("aetherium", OreVariant.NORMAL, 5),
                new RecipeIngredient("nebulite", OreVariant.NORMAL, 2),
                new RecipeIngredient("ultranium", OreVariant.NORMAL, 1),
                new RecipeIngredient("garnet", OreVariant.IONIZED, 1)
        ));
        addRecipe("singularity_breaker", "Singularity Breaker", SINGULARITY_BREAKER, List.of(
                new RecipeIngredient("rocc", OreVariant.NORMAL, 400),
                new RecipeIngredient("void_opal", OreVariant.NORMAL, 3),
                new RecipeIngredient("astral_prism", OreVariant.NORMAL, 1),
                new RecipeIngredient("gilded_relic", OreVariant.NORMAL, 1),
                new RecipeIngredient("celestium", OreVariant.IONIZED, 1)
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