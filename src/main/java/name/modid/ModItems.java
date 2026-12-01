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
    public static final Item TELEPORT_ITEM = new ItemTeleport(new Item.Settings().maxCount(1));
    public static final Item SURFACE_RECALL = new ItemSurfaceRecall(new Item.Settings().maxCount(16));
    public static final Item CLUSTER_BOMB = new ItemClusterBomb(new Item.Settings().maxCount(16));
    public static final Item CAVE_LOCATOR = new ItemCaveLocator(new Item.Settings().maxCount(16));
    public static final Item LUCK_ELIXIR = new ItemLuckElixir(new Item.Settings().maxCount(16));
    public static final Item EVENT_CATALYST = new ItemEventCatalyst(new Item.Settings().maxCount(8));

    private static final Map<String, CraftableItemRecipe> ITEM_RECIPES = new LinkedHashMap<>();

    public static void registerItems() {
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "text_item"), TEXT_ITEM);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "teleport_item"), TELEPORT_ITEM);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "surface_recall"), SURFACE_RECALL);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "cluster_bomb"), CLUSTER_BOMB);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "cave_locator"), CAVE_LOCATOR);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "luck_elixir"), LUCK_ELIXIR);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "event_catalyst"), EVENT_CATALYST);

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
                    entries.add(TELEPORT_ITEM);
                    entries.add(SURFACE_RECALL);
                    entries.add(CLUSTER_BOMB);
                    entries.add(CAVE_LOCATOR);
                    entries.add(LUCK_ELIXIR);
                    entries.add(EVENT_CATALYST);
                    entries.add(ModPickaxes.DEFAULT_PICKAXE);
                    entries.add(ModPickaxes.LUNAR_CARVER);
                    entries.add(ModPickaxes.NOSTALGIC_AXE);
                    entries.add(ModPickaxes.NILAXE);
                    entries.add(ModPickaxes.FROSTBITE_MAUL);
                    entries.add(ModPickaxes.CELESTIAL_STRIKER);
                    entries.add(ModPickaxes.SINGULARITY_BREAKER);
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
