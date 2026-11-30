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
    public static final Item EVENT_CATALYST = new ItemEventCatalyst(new Item.Settings().maxCount(8));

    private static final Map<String, CraftableItemRecipe> ITEM_RECIPES = new LinkedHashMap<>();

    public static void registerItems() {
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "text_item"), TEXT_ITEM);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "teleport_item"), TELEPORT_ITEM);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "surface_recall"), SURFACE_RECALL);
        Registry.register(Registries.ITEM, new Identifier(GregvregsRng.MOD_ID, "event_catalyst"), EVENT_CATALYST);

        registerCraftableRecipes();
    }

    private static void registerCraftableRecipes() {
        ITEM_RECIPES.clear();

        // Easy utility craft: Surface Recall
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

        // Harder rare craft: Event Catalyst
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
                    entries.add(EVENT_CATALYST);
                    entries.add(ModPickaxes.DEFAULT_PICKAXE);
                    entries.add(ModPickaxes.LUNAR_CARVER);
                    entries.add(ModPickaxes.NOSTALGIC_AXE);
                    entries.add(ModPickaxes.NILAXE);
                    entries.add(ModPickaxes.FROSTBITE_MAUL);
                    entries.add(ModPickaxes.CELESTIAL_STRIKER);
                    entries.add(ModPickaxes.SINGULARITY_BREAKER);
                    entries.add(ModPickaxes.ZENITH_ANNIHILATOR);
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
