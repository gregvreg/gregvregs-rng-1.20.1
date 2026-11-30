package name.modid;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItems {

    public static final Item TEXT_ITEM = new Item(new Item.Settings());
    public static final Item TELEPORT_ITEM = new ItemTeleport(new Item.Settings().maxCount(1));

    public static void registerItems() {
        Registry.register(
                Registries.ITEM,
                new Identifier(GregvregsRng.MOD_ID, "text_item"),
                TEXT_ITEM
        );
        Registry.register(
                Registries.ITEM,
                new Identifier(GregvregsRng.MOD_ID, "teleport_item"),
                TELEPORT_ITEM
        );
    }

    public static void registerItemGroup() {
        ItemGroup group = FabricItemGroup.builder()
                .icon(() -> new ItemStack(ModPickaxes.ZENITH_ANNIHILATOR))
                .displayName(Text.translatable("itemGroup.gregvregs_rng.main"))
                .entries((displayContext, entries) -> {
                    entries.add(TELEPORT_ITEM);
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