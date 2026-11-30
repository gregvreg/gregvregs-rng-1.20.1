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

    // Layer blocks
    public static final RngOreBlock MOON_STONE = createOreBlock(Blocks.STONE, 2.0f, 6.0f, 0);
    public static final RngOreBlock MOON_MANTLE = createOreBlock(Blocks.DEEPSLATE, 2.4f, 6.0f, 0);
    public static final RngOreBlock MOON_CORE = createOreBlock(Blocks.NETHERRACK, 2.8f, 6.0f, 3);
    public static final RngOreBlock ROCC = createOreBlock(Blocks.OBSIDIAN, 3.2f, 8.0f, 2);

    // Common -> Mythic ores
    public static final RngOreBlock GARNET = createOreBlock(Blocks.STONE, 1.8f, 4.0f, 0);
    public static final RngOreBlock LUNARITE = createOreBlock(Blocks.STONE, 1.8f, 4.0f, 2);
    public static final RngOreBlock SELENITE = createOreBlock(Blocks.AMETHYST_BLOCK, 2.0f, 5.0f, 4);
    public static final RngOreBlock MOON_QUARTZ = createOreBlock(Blocks.QUARTZ_BLOCK, 2.2f, 5.0f, 3);
    public static final RngOreBlock CELESTIUM = createOreBlock(Blocks.AMETHYST_BLOCK, 2.4f, 6.0f, 6);
    public static final RngOreBlock ECLIPSE_SHARD = createOreBlock(Blocks.AMETHYST_BLOCK, 2.6f, 6.0f, 7);
    public static final RngOreBlock AETHERIUM = createOreBlock(Blocks.AMETHYST_BLOCK, 2.8f, 7.0f, 9);
    public static final RngOreBlock NEBULITE = createOreBlock(Blocks.AMETHYST_BLOCK, 3.0f, 8.0f, 10);
    public static final RngOreBlock VOID_OPAL = createOreBlock(Blocks.AMETHYST_BLOCK, 3.2f, 8.0f, 10);

    // Exotic+ Protected Ores
    public static final RngOreBlock ULTRANIUM = createOreBlock(Blocks.AMETHYST_BLOCK, 3.2f, 10.0f, 12);
    public static final RngOreBlock ASTRAL_PRISM = createOreBlock(Blocks.AMETHYST_BLOCK, 3.4f, 10.0f, 13);
    public static final RngOreBlock LUNARIS = createOreBlock(Blocks.AMETHYST_BLOCK, 3.6f, 12.0f, 14);
    public static final RngOreBlock SINGULARITY = createOreBlock(Blocks.AMETHYST_BLOCK, 3.8f, 12.0f, 15);

    // Cave Exclusive Ores
    public static final RngOreBlock GEODE_CRYSTAL = createOreBlock(Blocks.AMETHYST_BLOCK, 2.4f, 6.0f, 8);
    public static final RngOreBlock GILDED_RELIC = createOreBlock(Blocks.GOLD_BLOCK, 3.2f, 10.0f, 12);

    private static RngOreBlock createOreBlock(Block base, float hardness, float resistance, int luminance) {
        return new RngOreBlock(
                FabricBlockSettings.copyOf(base)
                        .strength(hardness, resistance)
                        .luminance(state -> {
                            OreVariant v = RngOreBlock.getVariant(state);
                            int bonus = v == OreVariant.SPECTRAL ? 5 : (v == OreVariant.IONIZED ? 3 : 0);
                            return Math.min(15, luminance + bonus);
                        })
        );
    }

    private static void registerBlock(String name, Block block) {
        Identifier id = new Identifier(GregvregsRng.MOD_ID, name);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
    }

    public static void registerBlocks() {
        registerBlock("unrevealed_rock", UNREVEALED_ROCK);

        registerBlock("moon_stone", MOON_STONE);
        registerBlock("moon_mantle", MOON_MANTLE);
        registerBlock("moon_core", MOON_CORE);
        registerBlock("rocc", ROCC);

        registerBlock("garnet", GARNET);
        registerBlock("lunarite", LUNARITE);
        registerBlock("selenite", SELENITE);
        registerBlock("moon_quartz", MOON_QUARTZ);
        registerBlock("celestium", CELESTIUM);
        registerBlock("eclipse_shard", ECLIPSE_SHARD);
        registerBlock("aetherium", AETHERIUM);
        registerBlock("nebulite", NEBULITE);
        registerBlock("void_opal", VOID_OPAL);

        registerBlock("ultranium", ULTRANIUM);
        registerBlock("astral_prism", ASTRAL_PRISM);
        registerBlock("lunaris", LUNARIS);
        registerBlock("singularity", SINGULARITY);

        registerBlock("geode_crystal", GEODE_CRYSTAL);
        registerBlock("gilded_relic", GILDED_RELIC);
    }
}