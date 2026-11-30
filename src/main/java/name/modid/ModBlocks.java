package name.modid;

import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlocks {

    public static final Block UNREVEALED_ROCK = new Block(
            FabricBlockSettings.copyOf(Blocks.STONE).strength(2.0f, 6.0f)
    );

    public static final Block MOON_STONE = new Block(
            FabricBlockSettings.copyOf(Blocks.STONE).strength(2.0f, 6.0f)
    );

    public static final Block GARNET = new Block(
            FabricBlockSettings.copyOf(Blocks.STONE).strength(1.5f, 4.0f)
    );

    public static final Block ULTRANIUM = new Block(
            FabricBlockSettings.copyOf(Blocks.AMETHYST_BLOCK).strength(3.0f, 8.0f)
    );

    private static void registerBlock(String name, Block block) {
        Identifier id = new Identifier(GregvregsRng.MOD_ID, name);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
    }

    public static void registerBlocks() {
        registerBlock("unrevealed_rock", UNREVEALED_ROCK);
        registerBlock("moon_stone", MOON_STONE);
        registerBlock("garnet", GARNET);
        registerBlock("ultranium", ULTRANIUM);
    }
}