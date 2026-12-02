package name.modid;

import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModBlocks {

    private static final List<Block> RARE_3D_BLOCKS = new ArrayList<>();
    private static final List<Block> EXOTIC_3D_BLOCKS = new ArrayList<>();

    public static final Block UNREVEALED_ROCK = new Block(
            FabricBlockSettings.copyOf(Blocks.STONE).strength(2.0f, 6.0f)
    );

    // === LAYER BLOCKS (4) ===
    public static final RngOreBlock MOON_STONE = createStandard(Blocks.STONE, 2.0f, 6.0f, 0);
    public static final RngOreBlock MOON_MANTLE = createStandard(Blocks.DEEPSLATE, 2.4f, 6.0f, 0);
    public static final RngOreBlock MOON_CORE = createStandard(Blocks.NETHERRACK, 2.8f, 6.0f, 3);
    public static final RngOreBlock ROCC = createStandard(Blocks.OBSIDIAN, 3.2f, 8.0f, 2);

    // === CAVE BASE WALL BLOCKS (4) ===
    public static final RngOreBlock FROZEN_ICE = createStandard(Blocks.PACKED_ICE, 1.6f, 4.0f, 2);
    public static final RngOreBlock GEODE_STONE = createStandard(Blocks.AMETHYST_BLOCK, 2.2f, 5.0f, 3);
    public static final RngOreBlock PRISMATIC_STONE = createStandard(Blocks.AMETHYST_BLOCK, 2.4f, 6.0f, 5);
    public static final RngOreBlock GILDED_STONE = createStandard(Blocks.GOLD_BLOCK, 2.6f, 6.0f, 6);

    // === LAYER 1: MOON STONE ORES ===
    public static final RngOreBlock GARNET = createStandard(Blocks.STONE, 1.8f, 4.0f, 0);
    public static final RngOreBlock LUNARITE = createStandard(Blocks.STONE, 1.8f, 4.0f, 2);
    public static final RngOreBlock MOON_IRON = createStandard(Blocks.IRON_ORE, 2.0f, 5.0f, 1);
    public static final RngOreBlock SELENITE = createStandard(Blocks.AMETHYST_BLOCK, 2.0f, 5.0f, 4);
    public static final RngOreBlock CRATER_OPAL = createStandard(Blocks.AMETHYST_BLOCK, 2.1f, 5.0f, 5);
    public static final RngOreBlock STARLIGHT_QUARTZ = createStandard(Blocks.QUARTZ_BLOCK, 2.2f, 5.0f, 7);
    public static final RareOreBlock MOONBEAM_CRYSTAL = createRare3D(Blocks.AMETHYST_BLOCK, 2.5f, 6.0f, 9);
    public static final RareOreBlock SILVER_ECLIPSE = createRare3D(Blocks.AMETHYST_BLOCK, 2.7f, 7.0f, 10);
    public static final RareOreBlock ULTRANIUM = createExotic3D(Blocks.AMETHYST_BLOCK, 3.2f, 10.0f, 12);
    public static final RareOreBlock SELENIC_HALO = createExotic3D(Blocks.AMETHYST_BLOCK, 3.3f, 10.0f, 13);
    public static final RareOreBlock LUNAR_COMET = createExotic3D(Blocks.AMETHYST_BLOCK, 3.5f, 12.0f, 14);
    public static final RareOreBlock CRESCENT_MONOLITH = createExotic3D(Blocks.AMETHYST_BLOCK, 3.5f, 12.0f, 14);
    public static final RareOreBlock PALE_SOVEREIGN = createExotic3D(Blocks.AMETHYST_BLOCK, 3.7f, 12.0f, 15);
    public static final RareOreBlock SILENT_APOGEE = createExotic3D(Blocks.AMETHYST_BLOCK, 3.7f, 12.0f, 15);
    public static final RareOreBlock MOONFALL_RELIC = createExotic3D(Blocks.AMETHYST_BLOCK, 4.0f, 14.0f, 15);
    public static final RareOreBlock EXDEUS = createExotic3D(Blocks.AMETHYST_BLOCK, 4.0f, 14.0f, 15);
    public static final RareOreBlock CELESTIAL_PULSAR = createExotic3D(Blocks.AMETHYST_BLOCK, 4.1f, 15.0f, 15);
    public static final RareOreBlock RETINA = createExotic3D(Blocks.AMETHYST_BLOCK, 4.1f, 15.0f, 15);

    // === LAYER 2: MOON MANTLE ORES ===
    public static final RngOreBlock MOON_QUARTZ = createStandard(Blocks.QUARTZ_BLOCK, 2.2f, 5.0f, 3);
    public static final RngOreBlock COBALT_DUST = createStandard(Blocks.DEEPSLATE, 2.3f, 5.0f, 4);
    public static final RngOreBlock CELESTIUM = createStandard(Blocks.AMETHYST_BLOCK, 2.4f, 6.0f, 6);
    public static final RngOreBlock ECLIPSE_SHARD = createStandard(Blocks.AMETHYST_BLOCK, 2.6f, 6.0f, 7);
    public static final RareOreBlock SOLARIS = createRare3D(Blocks.AMETHYST_BLOCK, 2.8f, 7.0f, 10);
    public static final RareOreBlock LUNAR_AMETHYST = createRare3D(Blocks.AMETHYST_BLOCK, 3.0f, 8.0f, 11);
    public static final RareOreBlock TWILIGHT_OPAL = createExotic3D(Blocks.AMETHYST_BLOCK, 3.2f, 10.0f, 12);
    public static final RareOreBlock UMBRIUM_STAR = createExotic3D(Blocks.AMETHYST_BLOCK, 3.3f, 10.0f, 13);
    public static final RareOreBlock MANTLE_PULSAR = createExotic3D(Blocks.AMETHYST_BLOCK, 3.5f, 12.0f, 14);
    public static final RareOreBlock ASTRAL_CONDUIT = createExotic3D(Blocks.AMETHYST_BLOCK, 3.5f, 12.0f, 14);
    public static final RareOreBlock ECLIPSE_ENGINE = createExotic3D(Blocks.AMETHYST_BLOCK, 3.7f, 12.0f, 15);
    public static final RareOreBlock INDIGO_PARADOX = createExotic3D(Blocks.AMETHYST_BLOCK, 3.7f, 12.0f, 15);
    public static final RareOreBlock TECTONIC_AEGIS = createExotic3D(Blocks.AMETHYST_BLOCK, 4.0f, 14.0f, 15);
    public static final RareOreBlock CHRYSALIS = createExotic3D(Blocks.AMETHYST_BLOCK, 4.0f, 14.0f, 15);
    public static final RareOreBlock EMERALD_ARCANA = createExotic3D(Blocks.AMETHYST_BLOCK, 4.1f, 15.0f, 15);
    public static final RareOreBlock MACHINA = createExotic3D(Blocks.AMETHYST_BLOCK, 4.1f, 15.0f, 15);

    // === LAYER 3: MOON CORE ORES ===
    public static final RngOreBlock MAGMA_CRYSTAL = createStandard(Blocks.MAGMA_BLOCK, 2.5f, 6.0f, 6);
    public static final RngOreBlock PYROCLAST = createStandard(Blocks.NETHERRACK, 2.6f, 6.0f, 8);
    public static final RngOreBlock CRIMSON_QUARTZ = createStandard(Blocks.NETHERRACK, 2.7f, 6.0f, 8);
    public static final RareOreBlock AETHERIUM = createRare3D(Blocks.AMETHYST_BLOCK, 2.8f, 7.0f, 10);
    public static final RareOreBlock NEBULITE = createRare3D(Blocks.AMETHYST_BLOCK, 3.0f, 8.0f, 11);
    public static final RareOreBlock SOLAR_FLARE = createExotic3D(Blocks.AMETHYST_BLOCK, 3.2f, 10.0f, 12);
    public static final RareOreBlock ASTRAL_PRISM = createExotic3D(Blocks.AMETHYST_BLOCK, 3.4f, 10.0f, 13);
    public static final RareOreBlock SUPERNOVA = createExotic3D(Blocks.AMETHYST_BLOCK, 3.6f, 12.0f, 14);
    public static final RareOreBlock HYPERION_CORE = createExotic3D(Blocks.AMETHYST_BLOCK, 3.6f, 12.0f, 14);
    public static final RareOreBlock CORONA_VORTEX = createExotic3D(Blocks.AMETHYST_BLOCK, 3.8f, 12.0f, 15);
    public static final RareOreBlock CRIMSON_QUASAR = createExotic3D(Blocks.AMETHYST_BLOCK, 3.8f, 12.0f, 15);
    public static final RareOreBlock HELIOS_COLLAPSE = createExotic3D(Blocks.AMETHYST_BLOCK, 4.0f, 14.0f, 15);
    public static final RareOreBlock ASTRAL_GALAXY = createExotic3D(Blocks.AMETHYST_BLOCK, 4.1f, 15.0f, 15);
    public static final RareOreBlock UNSTABLE_MEGACORE = createExotic3D(Blocks.AMETHYST_BLOCK, 4.1f, 15.0f, 15);
    public static final RareOreBlock INFINICTRITE = createExotic3D(Blocks.AMETHYST_BLOCK, 4.2f, 16.0f, 15);

    // === LAYER 4: ROCC ORES ===
    public static final RngOreBlock DARK_ROCC_GEM = createStandard(Blocks.OBSIDIAN, 2.8f, 7.0f, 5);
    public static final RngOreBlock ABYSSAL_SHARD = createStandard(Blocks.OBSIDIAN, 3.0f, 8.0f, 7);
    public static final RareOreBlock VOID_CRYSTAL = createRare3D(Blocks.AMETHYST_BLOCK, 3.1f, 8.0f, 10);
    public static final RareOreBlock VOID_OPAL = createRare3D(Blocks.AMETHYST_BLOCK, 3.2f, 8.0f, 11);
    public static final RareOreBlock CHRONO_CRYSTAL = createExotic3D(Blocks.AMETHYST_BLOCK, 3.4f, 10.0f, 12);
    public static final RareOreBlock NULL_PRISM = createExotic3D(Blocks.AMETHYST_BLOCK, 3.5f, 10.0f, 13);
    public static final RareOreBlock LUNARIS = createExotic3D(Blocks.AMETHYST_BLOCK, 3.6f, 12.0f, 14);
    public static final RareOreBlock OBLIVION_SPIRE = createExotic3D(Blocks.AMETHYST_BLOCK, 3.6f, 12.0f, 14);
    public static final RareOreBlock SINGULARITY = createExotic3D(Blocks.AMETHYST_BLOCK, 3.8f, 12.0f, 15);
    public static final RareOreBlock VOID_SOVEREIGN = createExotic3D(Blocks.AMETHYST_BLOCK, 3.8f, 12.0f, 15);
    public static final RareOreBlock EVENT_HORIZON = createExotic3D(Blocks.AMETHYST_BLOCK, 4.0f, 14.0f, 15);
    public static final RareOreBlock CHAOTIC_ANOMALY = createExotic3D(Blocks.AMETHYST_BLOCK, 4.1f, 15.0f, 15);
    public static final RareOreBlock FICTION = createExotic3D(Blocks.AMETHYST_BLOCK, 4.2f, 16.0f, 15);
    public static final RareOreBlock ZENITH_CORE = createExotic3D(Blocks.AMETHYST_BLOCK, 4.2f, 16.0f, 15);

    // === CAVE EXCLUSIVE ORES (12) ===
    public static final RngOreBlock FROSTBITE = createStandard(Blocks.BLUE_ICE, 2.0f, 5.0f, 6);
    public static final RareOreBlock GLACIER_HEART = createRare3D(Blocks.BLUE_ICE, 3.0f, 8.0f, 12);
    public static final RareOreBlock CRYO_MONARCH = createExotic3D(Blocks.BLUE_ICE, 4.0f, 14.0f, 15);
    public static final RngOreBlock GEODE_CRYSTAL = createStandard(Blocks.AMETHYST_BLOCK, 2.4f, 6.0f, 8);
    public static final RareOreBlock AMETHYST_CORE = createRare3D(Blocks.AMETHYST_BLOCK, 2.8f, 8.0f, 11);
    public static final RareOreBlock GEODE_LEVIATHAN = createExotic3D(Blocks.AMETHYST_BLOCK, 4.1f, 15.0f, 15);
    public static final RngOreBlock CHROMA_SHARD = createStandard(Blocks.AMETHYST_BLOCK, 2.6f, 6.0f, 9);
    public static final RareOreBlock PRISMARA = createExotic3D(Blocks.AMETHYST_BLOCK, 3.2f, 10.0f, 13);
    public static final RareOreBlock CHROMATIC_NEXUS = createExotic3D(Blocks.AMETHYST_BLOCK, 4.1f, 15.0f, 15);
    public static final RareOreBlock GILDED_RELIC = createExotic3D(Blocks.GOLD_BLOCK, 3.2f, 10.0f, 13);
    public static final RareOreBlock AURELIA = createExotic3D(Blocks.GOLD_BLOCK, 3.6f, 12.0f, 15);
    public static final RareOreBlock SOVEREIGN_AURORA = createExotic3D(Blocks.GOLD_BLOCK, 4.1f, 15.0f, 15);

    // === WORLD 1: NATURA — 9 LAYER BASE BLOCKS ===
    public static final RngOreBlock NATURA_STONE = createStandard(Blocks.STONE, 1.8f, 5.0f, 0);
    public static final RngOreBlock NATURA_BASALT = createStandard(Blocks.BASALT, 2.0f, 6.0f, 0);
    public static final RngOreBlock NATURA_GRANITE = createStandard(Blocks.GRANITE, 2.1f, 6.0f, 0);
    public static final RngOreBlock NATURA_DIORITE = createStandard(Blocks.DIORITE, 2.2f, 6.0f, 1);
    public static final RngOreBlock NATURA_OBSIDIAN = createStandard(Blocks.OBSIDIAN, 2.8f, 8.0f, 2);
    public static final RngOreBlock NATURA_MARBLE = createStandard(Blocks.QUARTZ_BLOCK, 2.4f, 6.0f, 3);
    public static final RngOreBlock NATURA_MANTLE = createStandard(Blocks.NETHERRACK, 2.7f, 7.0f, 4);
    public static final RngOreBlock NATURA_OUTER_CORE = createStandard(Blocks.MAGMA_BLOCK, 3.0f, 8.0f, 6);
    public static final RngOreBlock NATURA_INNER_CORE = createStandard(Blocks.MAGMA_BLOCK, 3.3f, 9.0f, 9);

    // === WORLD 1: NATURA — 10 SIGNATURE ORES ===
    public static final RngOreBlock AMBER_SHARD = createStandard(Blocks.STONE, 1.8f, 4.0f, 3);
    public static final RngOreBlock EMERALD_VEIN = createStandard(Blocks.EMERALD_ORE, 2.0f, 5.0f, 4);
    public static final RngOreBlock JADE_LOTUS = createStandard(Blocks.AMETHYST_BLOCK, 2.3f, 6.0f, 6);
    public static final RngOreBlock OBSIDIAN_HEART = createStandard(Blocks.OBSIDIAN, 2.8f, 8.0f, 8);
    public static final RareOreBlock MARBLE_SERAPH = createRare3D(Blocks.QUARTZ_BLOCK, 2.9f, 8.0f, 10);
    public static final RareOreBlock MAGMA_TITAN = createRare3D(Blocks.MAGMA_BLOCK, 3.2f, 9.0f, 12);
    public static final RareOreBlock VERDANT_CROWN = createExotic3D(Blocks.EMERALD_BLOCK, 3.4f, 10.0f, 13);
    public static final RareOreBlock GAIA_MONOLITH = createExotic3D(Blocks.EMERALD_BLOCK, 4.0f, 14.0f, 15);
    public static final RareOreBlock WORLD_TREE_HEART = createExotic3D(Blocks.GOLD_BLOCK, 4.1f, 15.0f, 15);
    public static final RareOreBlock TERRANOVA_ZENITH = createExotic3D(Blocks.GOLD_BLOCK, 4.3f, 16.0f, 15);

    // === WORLD 1: NATURA — 18 EXPANSION ORES ACROSS ALL 9 LAYERS ===
    public static final RngOreBlock COPPER_QUARTZ = createStandard(Blocks.STONE, 1.8f, 4.0f, 2);
    public static final RngOreBlock MOSS_AGATE = createStandard(Blocks.STONE, 1.9f, 5.0f, 3);
    public static final RareOreBlock SYLVAN_PRISM = createExotic3D(Blocks.EMERALD_BLOCK, 3.3f, 10.0f, 13);
    public static final RngOreBlock BASALT_RUBY = createStandard(Blocks.BASALT, 2.0f, 5.0f, 3);
    public static final RngOreBlock CINDER_TOPAZ = createStandard(Blocks.BASALT, 2.2f, 6.0f, 5);
    public static final RareOreBlock VOLCANIC_HALO = createExotic3D(Blocks.MAGMA_BLOCK, 3.5f, 12.0f, 14);
    public static final RngOreBlock ROSE_BERYL = createStandard(Blocks.GRANITE, 2.1f, 5.0f, 4);
    public static final RngOreBlock GRANITE_GARNET = createStandard(Blocks.GRANITE, 2.4f, 6.0f, 7);
    public static final RareOreBlock CRIMSON_LOTUS = createExotic3D(Blocks.AMETHYST_BLOCK, 3.3f, 10.0f, 12);
    public static final RngOreBlock IVORY_OPAL = createStandard(Blocks.DIORITE, 2.3f, 6.0f, 6);
    public static final RareOreBlock ALABASTER_STAR = createRare3D(Blocks.QUARTZ_BLOCK, 2.8f, 8.0f, 10);
    public static final RareOreBlock SERAPHIC_SPIRE = createExotic3D(Blocks.QUARTZ_BLOCK, 3.7f, 12.0f, 15);
    public static final RngOreBlock AMETHYST_OBSIDIAN = createStandard(Blocks.OBSIDIAN, 2.6f, 8.0f, 6);
    public static final RareOreBlock ABYSSAL_AMETHYST = createRare3D(Blocks.OBSIDIAN, 3.1f, 9.0f, 11);
    public static final RareOreBlock UMBRAL_CITADEL = createExotic3D(Blocks.OBSIDIAN, 4.0f, 14.0f, 15);
    public static final RngOreBlock GOLDEN_MARBLE = createStandard(Blocks.QUARTZ_BLOCK, 2.5f, 7.0f, 8);
    public static final RareOreBlock OLYMPIAN_CROWN = createExotic3D(Blocks.GOLD_BLOCK, 3.6f, 12.0f, 14);
    public static final RareOreBlock AETHER_GENESIS = createExotic3D(Blocks.EMERALD_BLOCK, 4.2f, 16.0f, 15);

    // === v2.4.0: 12 New Unfathomable & Otherworldly Blocks (Strict 1-Layer & Cave Quotas!) ===
    public static final RareOreBlock SYLVAN_MONOLITH = createExotic3D(Blocks.EMERALD_BLOCK, 3.8f, 14.0f, 15);
    public static final RareOreBlock PYROCLASM_HEART = createExotic3D(Blocks.MAGMA_BLOCK, 3.9f, 14.0f, 15);
    public static final RareOreBlock CRIMSON_SANCTUM = createExotic3D(Blocks.REDSTONE_BLOCK, 4.0f, 14.0f, 15);
    public static final RareOreBlock IVORY_ASCENSION = createExotic3D(Blocks.QUARTZ_BLOCK, 4.0f, 14.0f, 15);
    public static final RareOreBlock TECTONIC_CORE = createExotic3D(Blocks.DEEPSLATE, 4.1f, 15.0f, 15);
    public static final RareOreBlock SOLAR_CRUCIBLE = createExotic3D(Blocks.GOLD_BLOCK, 4.1f, 15.0f, 15);
    public static final RareOreBlock CORE_CATACLYSM = createExotic3D(Blocks.NETHERITE_BLOCK, 4.2f, 16.0f, 15);
    public static final RareOreBlock HYPERION_ECLIPSE = createExotic3D(Blocks.GOLD_BLOCK, 4.3f, 16.0f, 15);
    public static final RareOreBlock SOLARIS_IMPERIUM = createExotic3D(Blocks.GLOWSTONE, 4.4f, 17.0f, 15);
    public static final RareOreBlock AMETHYST_SANCTUM = createExotic3D(Blocks.AMETHYST_BLOCK, 3.9f, 14.0f, 15);
    public static final RareOreBlock PRISM_SINGULARITY = createExotic3D(Blocks.DIAMOND_BLOCK, 4.0f, 14.0f, 15);
    public static final RareOreBlock AURELIAN_VAULT = createExotic3D(Blocks.GOLD_BLOCK, 4.1f, 15.0f, 15);

    private static FabricBlockSettings oreSettings(Block base, float hardness, float resistance, int luminance) {
        return FabricBlockSettings.copyOf(base)
                .strength(hardness, resistance)
                .luminance(state -> {
                    OreVariant v = RngOreBlock.getVariant(state);
                    int bonus = v == OreVariant.SPECTRAL ? 5 : (v == OreVariant.IONIZED ? 3 : 0);
                    return Math.min(15, luminance + bonus);
                });
    }

    private static RngOreBlock createStandard(Block base, float hardness, float resistance, int luminance) {
        return new RngOreBlock(oreSettings(base, hardness, resistance, luminance));
    }

    private static RareOreBlock createRare3D(Block base, float hardness, float resistance, int luminance) {
        RareOreBlock block = new RareOreBlock(oreSettings(base, hardness, resistance, luminance));
        RARE_3D_BLOCKS.add(block);
        return block;
    }

    private static RareOreBlock createExotic3D(Block base, float hardness, float resistance, int luminance) {
        RareOreBlock block = new RareOreBlock(oreSettings(base, hardness, resistance, luminance)
                .nonOpaque()
                .emissiveLighting((state, world, pos) -> true));
        RARE_3D_BLOCKS.add(block);
        EXOTIC_3D_BLOCKS.add(block);
        return block;
    }

    public static List<Block> getRare3DBlocks() {
        return Collections.unmodifiableList(RARE_3D_BLOCKS);
    }

    public static List<Block> getExotic3DBlocks() {
        return Collections.unmodifiableList(EXOTIC_3D_BLOCKS);
    }

    private static void registerBlock(String name, Block block) {
        Identifier id = new Identifier(GregvregsRng.MOD_ID, name);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
    }

    public static void registerBlocks() {
        registerBlock("unrevealed_rock", UNREVEALED_ROCK);

        // Layers
        registerBlock("moon_stone", MOON_STONE);
        registerBlock("moon_mantle", MOON_MANTLE);
        registerBlock("moon_core", MOON_CORE);
        registerBlock("rocc", ROCC);

        // Cave bases
        registerBlock("frozen_ice", FROZEN_ICE);
        registerBlock("geode_stone", GEODE_STONE);
        registerBlock("prismatic_stone", PRISMATIC_STONE);
        registerBlock("gilded_stone", GILDED_STONE);

        // Layer 1: Moon Stone
        registerBlock("garnet", GARNET);
        registerBlock("lunarite", LUNARITE);
        registerBlock("moon_iron", MOON_IRON);
        registerBlock("selenite", SELENITE);
        registerBlock("crater_opal", CRATER_OPAL);
        registerBlock("starlight_quartz", STARLIGHT_QUARTZ);
        registerBlock("moonbeam_crystal", MOONBEAM_CRYSTAL);
        registerBlock("silver_eclipse", SILVER_ECLIPSE);
        registerBlock("ultranium", ULTRANIUM);
        registerBlock("selenic_halo", SELENIC_HALO);
        registerBlock("lunar_comet", LUNAR_COMET);
        registerBlock("crescent_monolith", CRESCENT_MONOLITH);
        registerBlock("pale_sovereign", PALE_SOVEREIGN);
        registerBlock("silent_apogee", SILENT_APOGEE);
        registerBlock("moonfall_relic", MOONFALL_RELIC);
        registerBlock("exdeus", EXDEUS);
        registerBlock("celestial_pulsar", CELESTIAL_PULSAR);
        registerBlock("retina", RETINA);

        // Layer 2: Moon Mantle
        registerBlock("moon_quartz", MOON_QUARTZ);
        registerBlock("cobalt_dust", COBALT_DUST);
        registerBlock("celestium", CELESTIUM);
        registerBlock("eclipse_shard", ECLIPSE_SHARD);
        registerBlock("solaris", SOLARIS);
        registerBlock("lunar_amethyst", LUNAR_AMETHYST);
        registerBlock("twilight_opal", TWILIGHT_OPAL);
        registerBlock("umbrium_star", UMBRIUM_STAR);
        registerBlock("mantle_pulsar", MANTLE_PULSAR);
        registerBlock("astral_conduit", ASTRAL_CONDUIT);
        registerBlock("eclipse_engine", ECLIPSE_ENGINE);
        registerBlock("indigo_paradox", INDIGO_PARADOX);
        registerBlock("tectonic_aegis", TECTONIC_AEGIS);
        registerBlock("chrysalis", CHRYSALIS);
        registerBlock("emerald_arcana", EMERALD_ARCANA);
        registerBlock("machina", MACHINA);

        // Layer 3: Moon Core
        registerBlock("magma_crystal", MAGMA_CRYSTAL);
        registerBlock("pyroclast", PYROCLAST);
        registerBlock("crimson_quartz", CRIMSON_QUARTZ);
        registerBlock("aetherium", AETHERIUM);
        registerBlock("nebulite", NEBULITE);
        registerBlock("solar_flare", SOLAR_FLARE);
        registerBlock("astral_prism", ASTRAL_PRISM);
        registerBlock("supernova", SUPERNOVA);
        registerBlock("hyperion_core", HYPERION_CORE);
        registerBlock("corona_vortex", CORONA_VORTEX);
        registerBlock("crimson_quasar", CRIMSON_QUASAR);
        registerBlock("helios_collapse", HELIOS_COLLAPSE);
        registerBlock("astral_galaxy", ASTRAL_GALAXY);
        registerBlock("unstable_megacore", UNSTABLE_MEGACORE);
        registerBlock("infinictrite", INFINICTRITE);

        // Layer 4: Rocc
        registerBlock("dark_rocc_gem", DARK_ROCC_GEM);
        registerBlock("abyssal_shard", ABYSSAL_SHARD);
        registerBlock("void_crystal", VOID_CRYSTAL);
        registerBlock("void_opal", VOID_OPAL);
        registerBlock("chrono_crystal", CHRONO_CRYSTAL);
        registerBlock("null_prism", NULL_PRISM);
        registerBlock("lunaris", LUNARIS);
        registerBlock("oblivion_spire", OBLIVION_SPIRE);
        registerBlock("singularity", SINGULARITY);
        registerBlock("void_sovereign", VOID_SOVEREIGN);
        registerBlock("event_horizon", EVENT_HORIZON);
        registerBlock("chaotic_anomaly", CHAOTIC_ANOMALY);
        registerBlock("fiction", FICTION);
        registerBlock("zenith_core", ZENITH_CORE);

        // Cave exclusives
        registerBlock("frostbite", FROSTBITE);
        registerBlock("glacier_heart", GLACIER_HEART);
        registerBlock("cryo_monarch", CRYO_MONARCH);
        registerBlock("geode_crystal", GEODE_CRYSTAL);
        registerBlock("amethyst_core", AMETHYST_CORE);
        registerBlock("geode_leviathan", GEODE_LEVIATHAN);
        registerBlock("chroma_shard", CHROMA_SHARD);
        registerBlock("prismara", PRISMARA);
        registerBlock("chromatic_nexus", CHROMATIC_NEXUS);
        registerBlock("gilded_relic", GILDED_RELIC);
        registerBlock("aurelia", AURELIA);
        registerBlock("sovereign_aurora", SOVEREIGN_AURORA);

        // World 1: Natura layers & signature ores
        registerBlock("natura_stone", NATURA_STONE);
        registerBlock("natura_basalt", NATURA_BASALT);
        registerBlock("natura_granite", NATURA_GRANITE);
        registerBlock("natura_diorite", NATURA_DIORITE);
        registerBlock("natura_obsidian", NATURA_OBSIDIAN);
        registerBlock("natura_marble", NATURA_MARBLE);
        registerBlock("natura_mantle", NATURA_MANTLE);
        registerBlock("natura_outer_core", NATURA_OUTER_CORE);
        registerBlock("natura_inner_core", NATURA_INNER_CORE);
        registerBlock("amber_shard", AMBER_SHARD);
        registerBlock("emerald_vein", EMERALD_VEIN);
        registerBlock("jade_lotus", JADE_LOTUS);
        registerBlock("obsidian_heart", OBSIDIAN_HEART);
        registerBlock("marble_seraph", MARBLE_SERAPH);
        registerBlock("magma_titan", MAGMA_TITAN);
        registerBlock("verdant_crown", VERDANT_CROWN);
        registerBlock("gaia_monolith", GAIA_MONOLITH);
        registerBlock("world_tree_heart", WORLD_TREE_HEART);
        registerBlock("terranova_zenith", TERRANOVA_ZENITH);
        registerBlock("copper_quartz", COPPER_QUARTZ);
        registerBlock("moss_agate", MOSS_AGATE);
        registerBlock("sylvan_prism", SYLVAN_PRISM);
        registerBlock("basalt_ruby", BASALT_RUBY);
        registerBlock("cinder_topaz", CINDER_TOPAZ);
        registerBlock("volcanic_halo", VOLCANIC_HALO);
        registerBlock("rose_beryl", ROSE_BERYL);
        registerBlock("granite_garnet", GRANITE_GARNET);
        registerBlock("crimson_lotus", CRIMSON_LOTUS);
        registerBlock("ivory_opal", IVORY_OPAL);
        registerBlock("alabaster_star", ALABASTER_STAR);
        registerBlock("seraphic_spire", SERAPHIC_SPIRE);
        registerBlock("amethyst_obsidian", AMETHYST_OBSIDIAN);
        registerBlock("abyssal_amethyst", ABYSSAL_AMETHYST);
        registerBlock("umbral_citadel", UMBRAL_CITADEL);
        registerBlock("golden_marble", GOLDEN_MARBLE);
        registerBlock("olympian_crown", OLYMPIAN_CROWN);
        registerBlock("aether_genesis", AETHER_GENESIS);
        registerBlock("sylvan_monolith", SYLVAN_MONOLITH);
        registerBlock("pyroclasm_heart", PYROCLASM_HEART);
        registerBlock("crimson_sanctum", CRIMSON_SANCTUM);
        registerBlock("ivory_ascension", IVORY_ASCENSION);
        registerBlock("tectonic_core", TECTONIC_CORE);
        registerBlock("solar_crucible", SOLAR_CRUCIBLE);
        registerBlock("core_cataclysm", CORE_CATACLYSM);
        registerBlock("hyperion_eclipse", HYPERION_ECLIPSE);
        registerBlock("solaris_imperium", SOLARIS_IMPERIUM);
        registerBlock("amethyst_sanctum", AMETHYST_SANCTUM);
        registerBlock("prism_singularity", PRISM_SINGULARITY);
        registerBlock("aurelian_vault", AURELIAN_VAULT);
    }
}