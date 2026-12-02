package name.modid;

import net.minecraft.block.Block;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Central registry of all 68 mineable blocks:
 * - Each of the 4 layers has its OWN unique ores across all tiers, including at least
 *   1 Exotic, 1 Exquisite, 2 Transcendent, 2 Enigmatic, and 1 Unfathomable (plus Zenith in Rocc).
 * - Special caves (Frozen, Geode, Prismatic) spawn strictly their own base block + cave exclusives.
 */
public class OreRegistry {

    public record OreDefinition(
            String id,
            String displayName,
            RngOreBlock block,
            OreTier tier,
            double baseRarity,
            int hudColor,
            Set<MineLayer> layers,
            Set<CaveType> exclusiveCaves,
            boolean caveBaseBlock,
            String customSpawnMessage
    ) {
        public boolean isProtected() {
            return tier.isProtectedOre();
        }

        public boolean isCaveExclusive() {
            return !exclusiveCaves.isEmpty();
        }

        public String resolveSpawnMessage() {
            if (customSpawnMessage != null && !customSpawnMessage.isEmpty()) {
                return customSpawnMessage;
            }
            return tier.getDefaultSpawnMessage();
        }
    }

    public record RolledOre(OreDefinition ore, OreVariant variant) {
    }

    private static final Map<String, OreDefinition> BY_ID = new LinkedHashMap<>();
    private static final Map<Block, OreDefinition> BY_BLOCK = new HashMap<>();
    private static final List<OreDefinition> ROLLABLE_ORES = new ArrayList<>();

    public static void registerOres() {
        BY_ID.clear();
        BY_BLOCK.clear();
        ROLLABLE_ORES.clear();

        List<OreDefinition> staging = new ArrayList<>();

        // === LAYER 1: MOON STONE (15 unique ores: Common -> Unfathomable) ===
        add(staging, "garnet", "Garnet", ModBlocks.GARNET, OreTier.COMMON, 7.0, 0xFFCC4444, MineLayer.MOON_STONE, null);
        add(staging, "lunarite", "Lunarite", ModBlocks.LUNARITE, OreTier.COMMON, 16.0, 0xFF87CEEB, MineLayer.MOON_STONE, null);
        add(staging, "moon_iron", "Moon Iron", ModBlocks.MOON_IRON, OreTier.COMMON, 32.0, 0xFFC3C6D0, MineLayer.MOON_STONE, null);
        add(staging, "selenite", "Selenite", ModBlocks.SELENITE, OreTier.UNCOMMON, 75.0, 0xFFDCEEF8, MineLayer.MOON_STONE, null);
        add(staging, "crater_opal", "Crater Opal", ModBlocks.CRATER_OPAL, OreTier.RARE, 200.0, 0xFF91EBC3, MineLayer.MOON_STONE, null);
        add(staging, "starlight_quartz", "Starlight Quartz", ModBlocks.STARLIGHT_QUARTZ, OreTier.MASTER, 850.0, 0xFFFFEE91, MineLayer.MOON_STONE, null);
        add(staging, "moonbeam_crystal", "Moonbeam Crystal", ModBlocks.MOONBEAM_CRYSTAL, OreTier.SURREAL, 3_800.0, 0xFFBEEBFF, MineLayer.MOON_STONE, null);
        add(staging, "silver_eclipse", "Silver Eclipse", ModBlocks.SILVER_ECLIPSE, OreTier.MYTHIC, 12_000.0, 0xFFE1DCFF, MineLayer.MOON_STONE, null);
        add(staging, "ultranium", "Ultranium", ModBlocks.ULTRANIUM, OreTier.EXOTIC, 125_000.0, 0xFFAF41FF, MineLayer.MOON_STONE, null);
        add(staging, "selenic_halo", "Selenic Halo", ModBlocks.SELENIC_HALO, OreTier.EXQUISITE, 360_000.0, 0xFFFFF0AF, MineLayer.MOON_STONE, null);
        add(staging, "lunar_comet", "Lunar Comet", ModBlocks.LUNAR_COMET, OreTier.TRANSCENDENT, 950_000.0, 0xFF69E1FF, MineLayer.MOON_STONE, null);
        add(staging, "crescent_monolith", "Crescent Monolith", ModBlocks.CRESCENT_MONOLITH, OreTier.TRANSCENDENT, 1_250_000.0, 0xFFD7C3FF, MineLayer.MOON_STONE, null);
        add(staging, "pale_sovereign", "Pale Sovereign", ModBlocks.PALE_SOVEREIGN, OreTier.ENIGMATIC, 3_200_000.0, 0xFFEBF5FF, MineLayer.MOON_STONE, null);
        add(staging, "silent_apogee", "Silent Apogee", ModBlocks.SILENT_APOGEE, OreTier.ENIGMATIC, 4_100_000.0, 0xFFA0FFEB, MineLayer.MOON_STONE, null);
        add(staging, "moonfall_relic", "Moonfall Relic", ModBlocks.MOONFALL_RELIC, OreTier.UNFATHOMABLE, 10_500_000.0, 0xFF91D7FF, MineLayer.MOON_STONE,
                "Silver dust suspends in mid-air as the pale moon fractures above the depths...");
        add(staging, "exdeus", "Exdeus", ModBlocks.EXDEUS, OreTier.UNFATHOMABLE, 13_500_000.0, 0xFFFFF0A8, MineLayer.MOON_STONE,
                "A blinding blade of ancient light descends through the stone, severing the dark...");
        add(staging, "celestial_pulsar", "Celestial Pulsar", ModBlocks.CELESTIAL_PULSAR, OreTier.OTHERWORLDLY, 28_000_000.0, 0xFF19A5FF, MineLayer.MOON_STONE,
                "Twin pillars of azure plasma tear through the lunar crust as a distant pulsar awakens...");
        add(staging, "retina", "Retina", ModBlocks.RETINA, OreTier.OTHERWORLDLY, 34_000_000.0, 0xFFFF3860, MineLayer.MOON_STONE,
                "You feel an overwhelming gaze lock onto your soul from deep within the rock...");

        // === LAYER 2: MOON MANTLE (13 unique ores: Common -> Unfathomable) ===
        add(staging, "moon_quartz", "Moon Quartz", ModBlocks.MOON_QUARTZ, OreTier.COMMON, 18.0, 0xFFEBE1F5, MineLayer.MOON_MANTLE, null);
        add(staging, "cobalt_dust", "Cobalt Dust", ModBlocks.COBALT_DUST, OreTier.UNCOMMON, 90.0, 0xFF3773F5, MineLayer.MOON_MANTLE, null);
        add(staging, "celestium", "Celestium", ModBlocks.CELESTIUM, OreTier.RARE, 320.0, 0xFF46A5FF, MineLayer.MOON_MANTLE, null);
        add(staging, "eclipse_shard", "Eclipse Shard", ModBlocks.ECLIPSE_SHARD, OreTier.MASTER, 1_200.0, 0xFFFF8723, MineLayer.MOON_MANTLE, null);
        add(staging, "solaris", "Solaris", ModBlocks.SOLARIS, OreTier.SURREAL, 4_500.0, 0xFFFFC32D, MineLayer.MOON_MANTLE, null);
        add(staging, "lunar_amethyst", "Lunar Amethyst", ModBlocks.LUNAR_AMETHYST, OreTier.MYTHIC, 15_000.0, 0xFFC35AFF, MineLayer.MOON_MANTLE, null);
        add(staging, "twilight_opal", "Twilight Opal", ModBlocks.TWILIGHT_OPAL, OreTier.EXOTIC, 145_000.0, 0xFF7D5FFF, MineLayer.MOON_MANTLE, null);
        add(staging, "umbrium_star", "Umbrium Star", ModBlocks.UMBRIUM_STAR, OreTier.EXQUISITE, 410_000.0, 0xFF5F9BFF, MineLayer.MOON_MANTLE, null);
        add(staging, "mantle_pulsar", "Mantle Pulsar", ModBlocks.MANTLE_PULSAR, OreTier.TRANSCENDENT, 1_050_000.0, 0xFF41EBFF, MineLayer.MOON_MANTLE, null);
        add(staging, "astral_conduit", "Astral Conduit", ModBlocks.ASTRAL_CONDUIT, OreTier.TRANSCENDENT, 1_350_000.0, 0xFFB973FF, MineLayer.MOON_MANTLE, null);
        add(staging, "eclipse_engine", "Eclipse Engine", ModBlocks.ECLIPSE_ENGINE, OreTier.ENIGMATIC, 3_500_000.0, 0xFFFF912D, MineLayer.MOON_MANTLE, null);
        add(staging, "indigo_paradox", "Indigo Paradox", ModBlocks.INDIGO_PARADOX, OreTier.ENIGMATIC, 4_400_000.0, 0xFF5F4BFF, MineLayer.MOON_MANTLE, null);
        add(staging, "tectonic_aegis", "Tectonic Aegis", ModBlocks.TECTONIC_AEGIS, OreTier.UNFATHOMABLE, 11_500_000.0, 0xFF55B9FF, MineLayer.MOON_MANTLE,
                "The mantle groans with ancient weight as radiant veins split the stone...");
        add(staging, "chrysalis", "Chrysalis", ModBlocks.CHRYSALIS, OreTier.UNFATHOMABLE, 14_000_000.0, 0xFFFF7AE5, MineLayer.MOON_MANTLE,
                "Iridescent scales drift through the stillness as a cosmic chrysalis unfolds its wings...");
        add(staging, "emerald_arcana", "Emerald Arcana", ModBlocks.EMERALD_ARCANA, OreTier.OTHERWORLDLY, 31_000_000.0, 0xFF28FF6B, MineLayer.MOON_MANTLE,
                "Ancient emerald seals unfurl in the dark, locking time itself around the mantle...");
        add(staging, "machina", "Machina", ModBlocks.MACHINA, OreTier.OTHERWORLDLY, 36_000_000.0, 0xFFFFB833, MineLayer.MOON_MANTLE,
                "Colossal gears grind to life beneath the mantle as an ancient machine awakens...");

        // === LAYER 3: MOON CORE (12 unique ores: Uncommon -> Unfathomable) ===
        add(staging, "magma_crystal", "Magma Crystal", ModBlocks.MAGMA_CRYSTAL, OreTier.UNCOMMON, 80.0, 0xFFFF5F28, MineLayer.MOON_CORE, null);
        add(staging, "pyroclast", "Pyroclast", ModBlocks.PYROCLAST, OreTier.RARE, 350.0, 0xFFFF3755, MineLayer.MOON_CORE, null);
        add(staging, "crimson_quartz", "Crimson Quartz", ModBlocks.CRIMSON_QUARTZ, OreTier.MASTER, 1_300.0, 0xFFEB2D4B, MineLayer.MOON_CORE, null);
        add(staging, "aetherium", "Aetherium", ModBlocks.AETHERIUM, OreTier.SURREAL, 4_200.0, 0xFF4BF5DC, MineLayer.MOON_CORE, null);
        add(staging, "nebulite", "Nebulite", ModBlocks.NEBULITE, OreTier.MYTHIC, 14_000.0, 0xFFEB4BE1, MineLayer.MOON_CORE, null);
        add(staging, "solar_flare", "Solar Flare", ModBlocks.SOLAR_FLARE, OreTier.EXOTIC, 160_000.0, 0xFFFF7D23, MineLayer.MOON_CORE, null);
        add(staging, "astral_prism", "Astral Prism", ModBlocks.ASTRAL_PRISM, OreTier.EXQUISITE, 430_000.0, 0xFFFF557D, MineLayer.MOON_CORE, null);
        add(staging, "supernova", "Supernova", ModBlocks.SUPERNOVA, OreTier.TRANSCENDENT, 1_100_000.0, 0xFFFFA523, MineLayer.MOON_CORE, null);
        add(staging, "hyperion_core", "Hyperion Core", ModBlocks.HYPERION_CORE, OreTier.TRANSCENDENT, 1_450_000.0, 0xFFFF5FB9, MineLayer.MOON_CORE, null);
        add(staging, "corona_vortex", "Corona Vortex", ModBlocks.CORONA_VORTEX, OreTier.ENIGMATIC, 3_600_000.0, 0xFFFFD741, MineLayer.MOON_CORE, null);
        add(staging, "crimson_quasar", "Crimson Quasar", ModBlocks.CRIMSON_QUASAR, OreTier.ENIGMATIC, 4_600_000.0, 0xFFFF2D5F, MineLayer.MOON_CORE, null);
        add(staging, "helios_collapse", "Helios Collapse", ModBlocks.HELIOS_COLLAPSE, OreTier.UNFATHOMABLE, 12_500_000.0, 0xFFFF8719, MineLayer.MOON_CORE,
                "A blinding furnace ignites beneath your feet as the core threatens to implode...");
        add(staging, "astral_galaxy", "Astral Galaxy", ModBlocks.ASTRAL_GALAXY, OreTier.OTHERWORLDLY, 33_000_000.0, 0xFF4BFFEB, MineLayer.MOON_CORE,
                "A miniature galaxy ignites within the core, bending the light of a thousand stars...");
        add(staging, "unstable_megacore", "Unstable Megacore", ModBlocks.UNSTABLE_MEGACORE, OreTier.OTHERWORLDLY, 38_000_000.0, 0xFFFF4D1A, MineLayer.MOON_CORE,
                "Warning sirens echo in your mind as a containment core reaches critical meltdown...");
        add(staging, "infinictrite", "Infinictrite", ModBlocks.INFINICTRITE, OreTier.ZENITH, 75_000_000.0, 0xFF70FFFF, MineLayer.MOON_CORE,
                "Time loops endlessly upon itself as the symbol of infinity materializes before you...");

        // === LAYER 4: ROCC (12 unique ores: Rare -> Zenith) ===
        add(staging, "dark_rocc_gem", "Dark Rocc Gem", ModBlocks.DARK_ROCC_GEM, OreTier.RARE, 240.0, 0xFF734BB9, MineLayer.ROCC, null);
        add(staging, "abyssal_shard", "Abyssal Shard", ModBlocks.ABYSSAL_SHARD, OreTier.MASTER, 1_500.0, 0xFF23B9D7, MineLayer.ROCC, null);
        add(staging, "void_crystal", "Void Crystal", ModBlocks.VOID_CRYSTAL, OreTier.SURREAL, 5_000.0, 0xFF9B41F5, MineLayer.ROCC, null);
        add(staging, "void_opal", "Void Opal", ModBlocks.VOID_OPAL, OreTier.MYTHIC, 18_000.0, 0xFF9646FF, MineLayer.ROCC, null);
        add(staging, "chrono_crystal", "Chrono Crystal", ModBlocks.CHRONO_CRYSTAL, OreTier.EXOTIC, 180_000.0, 0xFF5AFFAF, MineLayer.ROCC, null);
        add(staging, "null_prism", "Null Prism", ModBlocks.NULL_PRISM, OreTier.EXQUISITE, 480_000.0, 0xFFC3A5FF, MineLayer.ROCC, null);
        add(staging, "lunaris", "Lunaris", ModBlocks.LUNARIS, OreTier.TRANSCENDENT, 1_300_000.0, 0xFF64FFFF, MineLayer.ROCC, null);
        add(staging, "oblivion_spire", "Oblivion Spire", ModBlocks.OBLIVION_SPIRE, OreTier.TRANSCENDENT, 1_650_000.0, 0xFFAF37FF, MineLayer.ROCC, null);
        add(staging, "singularity", "Singularity", ModBlocks.SINGULARITY, OreTier.ENIGMATIC, 3_900_000.0, 0xFFFFD728, MineLayer.ROCC, null);
        add(staging, "void_sovereign", "Void Sovereign", ModBlocks.VOID_SOVEREIGN, OreTier.ENIGMATIC, 5_000_000.0, 0xFF7D2DFF, MineLayer.ROCC, null);
        add(staging, "event_horizon", "Event Horizon", ModBlocks.EVENT_HORIZON, OreTier.UNFATHOMABLE, 14_500_000.0, 0xFFFF2D73, MineLayer.ROCC,
                "Gravity folds inward as all surrounding light is devoured by the abyss...");
        add(staging, "chaotic_anomaly", "Chaotic Anomaly", ModBlocks.CHAOTIC_ANOMALY, OreTier.OTHERWORLDLY, 40_000_000.0, 0xFFDD2BFF, MineLayer.ROCC,
                "Reality fractures into impossible geometry as a chaotic anomaly bleeds into the abyss...");
        add(staging, "fiction", "Fiction", ModBlocks.FICTION, OreTier.IMAGINARY, 150_000_000.0, 0xFFFFFFFF, MineLayer.ROCC,
                "The laws of reality dissolve into blank pages as something purely fictional becomes real...");
        add(staging, "zenith_core", "Zenith Core", ModBlocks.ZENITH_CORE, OreTier.ZENITH, 82_000_000.0, 0xFF41FFD7, MineLayer.ROCC,
                "The fabric of the cosmos shatters in a blinding crescendo of eternal radiance...");

        // === CAVE EXCLUSIVES (15: Every special cave has >=1 Unfathomable + Otherworldly!) ===
        staging.add(new OreDefinition("frostbite", "Frostbite", ModBlocks.FROSTBITE, OreTier.UNCOMMON, 180.0, 0xFF37B9FF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.FROZEN), false, null));
        staging.add(new OreDefinition("glacier_heart", "Glacier Heart", ModBlocks.GLACIER_HEART, OreTier.MYTHIC, 9_500.0, 0xFF19F5FF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.FROZEN), false, null));
        staging.add(new OreDefinition("cryo_monarch", "Cryo Monarch", ModBlocks.CRYO_MONARCH, OreTier.UNFATHOMABLE, 1_800_000.0, 0xFF7CE8FF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.FROZEN), false,
                "Absolute zero sweeps through the cavern as an eternal glacier crown crystallizes..."));
        staging.add(new OreDefinition("geode_crystal", "Geode Crystal", ModBlocks.GEODE_CRYSTAL, OreTier.RARE, 420.0, 0xFFB95FFF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GEODE), false, null));
        staging.add(new OreDefinition("amethyst_core", "Amethyst Core", ModBlocks.AMETHYST_CORE, OreTier.SURREAL, 3_200.0, 0xFFEB69FF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GEODE), false, null));
        staging.add(new OreDefinition("amethyst_sanctum", "Amethyst Sanctum", ModBlocks.AMETHYST_SANCTUM, OreTier.UNFATHOMABLE, 2_000_000.0, 0xFFC86BFF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GEODE), false,
                "Resonant crystal spires erupt from the geode walls, humming in an ancient harmonic..."));
        staging.add(new OreDefinition("geode_leviathan", "Geode Leviathan", ModBlocks.GEODE_LEVIATHAN, OreTier.OTHERWORLDLY, 4_200_000.0, 0xFFD45EFF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GEODE), false,
                "A crystalline leviathan uncoils through the amethyst walls, resonating with a deafening chime..."));
        staging.add(new OreDefinition("chroma_shard", "Chroma Shard", ModBlocks.CHROMA_SHARD, OreTier.MASTER, 1_400.0, 0xFFFF5FD7,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.PRISMATIC), false, null));
        staging.add(new OreDefinition("prismara", "Prismara", ModBlocks.PRISMARA, OreTier.EXOTIC, 52_000.0, 0xFF64FFDC,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.PRISMATIC), false, null));
        staging.add(new OreDefinition("prism_singularity", "Prism Singularity", ModBlocks.PRISM_SINGULARITY, OreTier.UNFATHOMABLE, 2_200_000.0, 0xFF66FFE8,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.PRISMATIC), false,
                "Refracted rainbows fold inward into a blinding prismatic horizon..."));
        staging.add(new OreDefinition("chromatic_nexus", "Chromatic Nexus", ModBlocks.CHROMATIC_NEXUS, OreTier.OTHERWORLDLY, 4_500_000.0, 0xFFFF66FF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.PRISMATIC), false,
                "Every wavelength of the spectrum converges into a blinding prismatic singularity..."));
        staging.add(new OreDefinition("gilded_relic", "Gilded Relic", ModBlocks.GILDED_RELIC, OreTier.EXOTIC, 34_000.0, 0xFFFFCC33,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GILDED), false, null));
        staging.add(new OreDefinition("aurelia", "Aurelia", ModBlocks.AURELIA, OreTier.TRANSCENDENT, 240_000.0, 0xFFFFEB5F,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GILDED), false, null));
        staging.add(new OreDefinition("aurelian_vault", "Aurelian Vault", ModBlocks.AURELIAN_VAULT, OreTier.UNFATHOMABLE, 2_400_000.0, 0xFFFFD84D,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GILDED), false,
                "A gilded reliquary of ancient sun-gold unseals itself inside the vault..."));
        staging.add(new OreDefinition("sovereign_aurora", "Sovereign Aurora", ModBlocks.SOVEREIGN_AURORA, OreTier.OTHERWORLDLY, 5_000_000.0, 0xFFFFE047,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GILDED), false,
                "Blinding golden wings unfurl across the gilded vault as an ancient sovereign descends..."));

        // === WORLD 1: NATURA ORES (Strict 1-Layer Isolation! >=1 Unfathomable per layer, 3 Otherworldly, 1 Imaginary!) ===
        // Layer 1: STONE
        addNatura(staging, "copper_quartz", "Copper Quartz", ModBlocks.COPPER_QUARTZ, OreTier.COMMON, 9.0, 0xFFE08A4B, EnumSet.of(NaturaLayer.STONE), null);
        addNatura(staging, "amber_shard", "Amber Shard", ModBlocks.AMBER_SHARD, OreTier.COMMON, 14.0, 0xFFFFB833, EnumSet.of(NaturaLayer.STONE), null);
        addNatura(staging, "moss_agate", "Moss Agate", ModBlocks.MOSS_AGATE, OreTier.UNCOMMON, 48.0, 0xFF47C96B, EnumSet.of(NaturaLayer.STONE), null);
        addNatura(staging, "verdant_crown", "Verdant Crown", ModBlocks.VERDANT_CROWN, OreTier.EXOTIC, 130_000.0, 0xFF42FF85, EnumSet.of(NaturaLayer.STONE), null);
        addNatura(staging, "sylvan_prism", "Sylvan Prism", ModBlocks.SYLVAN_PRISM, OreTier.EXQUISITE, 350_000.0, 0xFF80FFB2, EnumSet.of(NaturaLayer.STONE), null);
        addNatura(staging, "sylvan_monolith", "Sylvan Monolith", ModBlocks.SYLVAN_MONOLITH, OreTier.UNFATHOMABLE, 10_500_000.0, 0xFF33FF88, EnumSet.of(NaturaLayer.STONE),
                "Emerald roots shatter the stone as an ancient forest monolith rises...");

        // Layer 2: BASALT
        addNatura(staging, "basalt_ruby", "Basalt Ruby", ModBlocks.BASALT_RUBY, OreTier.COMMON, 18.0, 0xFFE63956, EnumSet.of(NaturaLayer.BASALT), null);
        addNatura(staging, "emerald_vein", "Emerald Vein", ModBlocks.EMERALD_VEIN, OreTier.UNCOMMON, 65.0, 0xFF32E678, EnumSet.of(NaturaLayer.BASALT), null);
        addNatura(staging, "cinder_topaz", "Cinder Topaz", ModBlocks.CINDER_TOPAZ, OreTier.RARE, 210.0, 0xFFFFA033, EnumSet.of(NaturaLayer.BASALT), null);
        addNatura(staging, "volcanic_halo", "Volcanic Halo", ModBlocks.VOLCANIC_HALO, OreTier.TRANSCENDENT, 1_000_000.0, 0xFFFF5E26, EnumSet.of(NaturaLayer.BASALT), null);
        addNatura(staging, "pyroclasm_heart", "Pyroclasm Heart", ModBlocks.PYROCLASM_HEART, OreTier.UNFATHOMABLE, 11_000_000.0, 0xFFFF4D22, EnumSet.of(NaturaLayer.BASALT),
                "Superheated basalt cracks open as a molten pyroclastic heart ignites...");

        // Layer 3: GRANITE
        addNatura(staging, "rose_beryl", "Rose Beryl", ModBlocks.ROSE_BERYL, OreTier.UNCOMMON, 70.0, 0xFFFF85B8, EnumSet.of(NaturaLayer.GRANITE), null);
        addNatura(staging, "jade_lotus", "Jade Lotus", ModBlocks.JADE_LOTUS, OreTier.RARE, 260.0, 0xFF55FFB8, EnumSet.of(NaturaLayer.GRANITE), null);
        addNatura(staging, "granite_garnet", "Granite Garnet", ModBlocks.GRANITE_GARNET, OreTier.MASTER, 950.0, 0xFFD93B52, EnumSet.of(NaturaLayer.GRANITE), null);
        addNatura(staging, "crimson_lotus", "Crimson Lotus", ModBlocks.CRIMSON_LOTUS, OreTier.EXOTIC, 145_000.0, 0xFFFF427A, EnumSet.of(NaturaLayer.GRANITE), null);
        addNatura(staging, "crimson_sanctum", "Crimson Sanctum", ModBlocks.CRIMSON_SANCTUM, OreTier.UNFATHOMABLE, 11_500_000.0, 0xFFFF2A66, EnumSet.of(NaturaLayer.GRANITE),
                "Scarlet petals crystallize in mid-air as a crimson sanctum blooms within the granite...");

        // Layer 4: DIORITE
        addNatura(staging, "ivory_opal", "Ivory Opal", ModBlocks.IVORY_OPAL, OreTier.RARE, 290.0, 0xFFF2ECE1, EnumSet.of(NaturaLayer.DIORITE), null);
        addNatura(staging, "alabaster_star", "Alabaster Star", ModBlocks.ALABASTER_STAR, OreTier.SURREAL, 4_100.0, 0xFFFFFAE6, EnumSet.of(NaturaLayer.DIORITE), null);
        addNatura(staging, "seraphic_spire", "Seraphic Spire", ModBlocks.SERAPHIC_SPIRE, OreTier.ENIGMATIC, 3_600_000.0, 0xFFFFF4C2, EnumSet.of(NaturaLayer.DIORITE), null);
        addNatura(staging, "ivory_ascension", "Ivory Ascension", ModBlocks.IVORY_ASCENSION, OreTier.UNFATHOMABLE, 12_000_000.0, 0xFFFFFFE6, EnumSet.of(NaturaLayer.DIORITE),
                "Blinding alabaster light pierces the diorite as an angelic spire ascends...");

        // Layer 5: OBSIDIAN
        addNatura(staging, "amethyst_obsidian", "Amethyst Obsidian", ModBlocks.AMETHYST_OBSIDIAN, OreTier.RARE, 340.0, 0xFFA85CFF, EnumSet.of(NaturaLayer.OBSIDIAN), null);
        addNatura(staging, "obsidian_heart", "Obsidian Heart", ModBlocks.OBSIDIAN_HEART, OreTier.MASTER, 1_300.0, 0xFF8C47FF, EnumSet.of(NaturaLayer.OBSIDIAN), null);
        addNatura(staging, "abyssal_amethyst", "Abyssal Amethyst", ModBlocks.ABYSSAL_AMETHYST, OreTier.MYTHIC, 14_500.0, 0xFFBA6BFF, EnumSet.of(NaturaLayer.OBSIDIAN), null);
        addNatura(staging, "umbral_citadel", "Umbral Citadel", ModBlocks.UMBRAL_CITADEL, OreTier.UNFATHOMABLE, 12_500_000.0, 0xFF9E47FF, EnumSet.of(NaturaLayer.OBSIDIAN),
                "A shadowy fortress of fractured obsidian materializes out of the pitch-black depths...");

        // Layer 6: MARBLE
        addNatura(staging, "golden_marble", "Golden Marble", ModBlocks.GOLDEN_MARBLE, OreTier.MASTER, 1_400.0, 0xFFFFDE66, EnumSet.of(NaturaLayer.MARBLE), null);
        addNatura(staging, "marble_seraph", "Marble Seraph", ModBlocks.MARBLE_SERAPH, OreTier.SURREAL, 4_400.0, 0xFFF5F0FF, EnumSet.of(NaturaLayer.MARBLE), null);
        addNatura(staging, "olympian_crown", "Olympian Crown", ModBlocks.OLYMPIAN_CROWN, OreTier.TRANSCENDENT, 1_250_000.0, 0xFFFFE670, EnumSet.of(NaturaLayer.MARBLE), null);
        addNatura(staging, "gaia_monolith", "Gaia Monolith", ModBlocks.GAIA_MONOLITH, OreTier.UNFATHOMABLE, 13_000_000.0, 0xFF4DFF9E, EnumSet.of(NaturaLayer.MARBLE),
                "Ancient roots surge upward from the depths as the earth itself awakens...");

        // Layer 7: MANTLE
        addNatura(staging, "magma_titan", "Magma Titan", ModBlocks.MAGMA_TITAN, OreTier.MYTHIC, 16_000.0, 0xFFFF6622, EnumSet.of(NaturaLayer.MANTLE), null);
        addNatura(staging, "tectonic_core", "Tectonic Core", ModBlocks.TECTONIC_CORE, OreTier.UNFATHOMABLE, 13_500_000.0, 0xFFFF7A29, EnumSet.of(NaturaLayer.MANTLE),
                "Continental plates groan and shift as a tectonic dynamo awakens in the mantle...");
        addNatura(staging, "world_tree_heart", "World Tree Heart", ModBlocks.WORLD_TREE_HEART, OreTier.OTHERWORLDLY, 32_000_000.0, 0xFFFFD84D, EnumSet.of(NaturaLayer.MANTLE),
                "Golden leaves rain through solid stone as the Heart of the World Tree pulses...");

        // Layer 8: OUTER CORE
        addNatura(staging, "solar_crucible", "Solar Crucible", ModBlocks.SOLAR_CRUCIBLE, OreTier.UNFATHOMABLE, 14_000_000.0, 0xFFFFAA22, EnumSet.of(NaturaLayer.OUTER_CORE),
                "Radiant plasma arcs across the outer core as a solar crucible ignites...");
        addNatura(staging, "hyperion_eclipse", "Hyperion Eclipse", ModBlocks.HYPERION_ECLIPSE, OreTier.OTHERWORLDLY, 36_000_000.0, 0xFFFF8833, EnumSet.of(NaturaLayer.OUTER_CORE),
                "A blinding eclipse devours the molten outer core in rings of golden fire...");

        // Layer 9: INNER CORE
        addNatura(staging, "core_cataclysm", "Core Cataclysm", ModBlocks.CORE_CATACLYSM, OreTier.UNFATHOMABLE, 14_500_000.0, 0xFFFF3344, EnumSet.of(NaturaLayer.INNER_CORE),
                "Shockwaves rip through the planetary core as an unstable cataclysm erupts...");
        addNatura(staging, "solaris_imperium", "Solaris Imperium", ModBlocks.SOLARIS_IMPERIUM, OreTier.OTHERWORLDLY, 40_000_000.0, 0xFFFFEE55, EnumSet.of(NaturaLayer.INNER_CORE),
                "An imperial sun-crown blazes at the heart of Natura, scorching the bedrock...");
        addNatura(staging, "terranova_zenith", "Terranova Zenith", ModBlocks.TERRANOVA_ZENITH, OreTier.ZENITH, 80_000_000.0, 0xFFFF8C26, EnumSet.of(NaturaLayer.INNER_CORE),
                "The planetary core fractures into a blazing golden sun beneath the roots of Natura...");
        addNatura(staging, "aether_genesis", "Aether Genesis", ModBlocks.AETHER_GENESIS, OreTier.IMAGINARY, 155_000_000.0, 0xFF70FFCC, EnumSet.of(NaturaLayer.INNER_CORE),
                "Pure emerald light rewrites the bedrock beneath you as creation itself begins anew...");

        // Sort rollable ores rarest -> most common for Encyclopedia & HUD ordering
        staging.sort(Comparator.comparingDouble(OreDefinition::baseRarity).reversed());
        for (OreDefinition def : staging) {
            BY_ID.put(def.id(), def);
            BY_BLOCK.put(def.block(), def);
            ROLLABLE_ORES.add(def);
        }

        // === CAVE BASE WALL BLOCKS (4) ===
        registerBase("frozen_ice", "Frozen Ice", ModBlocks.FROZEN_ICE, 0xFF9ECCE8, EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.FROZEN), true);
        registerBase("geode_stone", "Geode Stone", ModBlocks.GEODE_STONE, 0xFF7B52A8, EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GEODE), true);
        registerBase("prismatic_stone", "Prismatic Stone", ModBlocks.PRISMATIC_STONE, 0xFF7870B8, EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.PRISMATIC), true);
        registerBase("gilded_stone", "Gilded Stone", ModBlocks.GILDED_STONE, 0xFFE0B44A, EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GILDED), true);

        // === LUNA REFUGE LAYER BLOCKS (4) ===
        registerBase("moon_stone", "Moon Stone", ModBlocks.MOON_STONE, 0xFFCCCCCC, EnumSet.of(MineLayer.MOON_STONE), EnumSet.noneOf(CaveType.class), false);
        registerBase("moon_mantle", "Moon Mantle", ModBlocks.MOON_MANTLE, 0xFF7A88B8, EnumSet.of(MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class), false);
        registerBase("moon_core", "Moon Core", ModBlocks.MOON_CORE, 0xFFD06878, EnumSet.of(MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class), false);
        registerBase("rocc", "Rocc", ModBlocks.ROCC, 0xFF8866CC, EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class), false);

        // === WORLD 1: NATURA LAYER BLOCKS (9) ===
        registerBase("natura_stone", "Stone", ModBlocks.NATURA_STONE, 0xFF9EA4AB, EnumSet.noneOf(MineLayer.class), EnumSet.noneOf(CaveType.class), false);
        registerBase("natura_basalt", "Basalt", ModBlocks.NATURA_BASALT, 0xFF5D6370, EnumSet.noneOf(MineLayer.class), EnumSet.noneOf(CaveType.class), false);
        registerBase("natura_granite", "Granite", ModBlocks.NATURA_GRANITE, 0xFFC2826E, EnumSet.noneOf(MineLayer.class), EnumSet.noneOf(CaveType.class), false);
        registerBase("natura_diorite", "Diorite", ModBlocks.NATURA_DIORITE, 0xFFDCE0E8, EnumSet.noneOf(MineLayer.class), EnumSet.noneOf(CaveType.class), false);
        registerBase("natura_obsidian", "Obsidian", ModBlocks.NATURA_OBSIDIAN, 0xFF6B4BA8, EnumSet.noneOf(MineLayer.class), EnumSet.noneOf(CaveType.class), false);
        registerBase("natura_marble", "Marble", ModBlocks.NATURA_MARBLE, 0xFFF2F4FA, EnumSet.noneOf(MineLayer.class), EnumSet.noneOf(CaveType.class), false);
        registerBase("natura_mantle", "Mantle", ModBlocks.NATURA_MANTLE, 0xFFD95F38, EnumSet.noneOf(MineLayer.class), EnumSet.noneOf(CaveType.class), false);
        registerBase("natura_outer_core", "Outer Core", ModBlocks.NATURA_OUTER_CORE, 0xFFFF8833, EnumSet.noneOf(MineLayer.class), EnumSet.noneOf(CaveType.class), false);
        registerBase("natura_inner_core", "Inner Core", ModBlocks.NATURA_INNER_CORE, 0xFFFFCC44, EnumSet.noneOf(MineLayer.class), EnumSet.noneOf(CaveType.class), false);
    }

    private static final Map<String, Set<NaturaLayer>> NATURA_ORE_LAYERS = new HashMap<>();

    private static void addNatura(
            List<OreDefinition> list, String id, String name, RngOreBlock block,
            OreTier tier, double rarity, int color, Set<NaturaLayer> naturaLayers, String customMsg
    ) {
        NATURA_ORE_LAYERS.put(id, naturaLayers);
        list.add(new OreDefinition(id, name, block, tier, rarity, color, EnumSet.noneOf(MineLayer.class), EnumSet.noneOf(CaveType.class), false, customMsg));
    }

    private static void add(
            List<OreDefinition> list, String id, String name, RngOreBlock block,
            OreTier tier, double rarity, int color, MineLayer layer, String customMsg
    ) {
        list.add(new OreDefinition(id, name, block, tier, rarity, color, EnumSet.of(layer), EnumSet.noneOf(CaveType.class), false, customMsg));
    }

    private static void registerBase(
            String id, String name, RngOreBlock block, int color,
            Set<MineLayer> layers, Set<CaveType> caves, boolean caveBase
    ) {
        OreDefinition def = new OreDefinition(id, name, block, OreTier.LAYER, 1.0, color, layers, caves, caveBase, null);
        BY_ID.put(id, def);
        BY_BLOCK.put(block, def);
    }

    public static OreDefinition getById(String id) { return BY_ID.get(id); }
    public static OreDefinition getByBlock(Block block) { return BY_BLOCK.get(block); }
    public static OreDefinition getLayerDefault(MineLayer layer) { return BY_ID.get(layer.getDefaultOreId()); }

    public static OreDefinition getCaveBaseBlock(CaveType caveType, MineLayer fallbackLayer) {
        if (caveType.getBaseWallOreId() != null) {
            OreDefinition base = BY_ID.get(caveType.getBaseWallOreId());
            if (base != null) return base;
        }
        return getLayerDefault(fallbackLayer);
    }

    public static Collection<OreDefinition> getAll() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    public static RolledOre rollLayerOre(Random random, int depth, float layerLuck, float variantLuckMultiplier) {
        MineLayer layer = MineLayer.sampleLayerAtDepth(depth, random);
        OreDefinition best = null;

        for (OreDefinition ore : ROLLABLE_ORES) {
            if (ore.isCaveExclusive()) continue;
            if (NATURA_ORE_LAYERS.containsKey(ore.id())) continue;
            if (!ore.layers().contains(layer)) continue;

            double chance = Math.min(0.85, layerLuck / ore.baseRarity());
            if (random.nextDouble() < chance) {
                if (best == null || ore.baseRarity() > best.baseRarity()) {
                    best = ore;
                }
            }
        }

        if (best == null) {
            return new RolledOre(getLayerDefault(layer), OreVariant.NORMAL);
        }
        OreVariant variant = rollVariant(random, best.tier(), variantLuckMultiplier);
        return new RolledOre(best, variant);
    }

    public static RolledOre rollNaturaLayerOre(Random random, int depth, float layerLuck, float variantLuckMultiplier) {
        NaturaLayer nLayer = NaturaLayer.sampleLayerAtDepth(depth, random);
        OreDefinition best = null;

        for (OreDefinition ore : ROLLABLE_ORES) {
            if (ore.isCaveExclusive()) continue;
            Set<NaturaLayer> nlSet = NATURA_ORE_LAYERS.get(ore.id());
            if (nlSet != null) {
                if (!nlSet.contains(nLayer)) continue;
            } else if (ore.tier().ordinal() >= OreTier.OTHERWORLDLY.ordinal()) {
                // Allow cross-world Otherworldly/Imaginary cosmic guests in deep Natura layers (Obsidian+)
                if (nLayer.ordinal() < NaturaLayer.OBSIDIAN.ordinal()) continue;
            } else {
                continue;
            }

            double chance = Math.min(0.85, layerLuck / ore.baseRarity());
            if (random.nextDouble() < chance) {
                if (best == null || ore.baseRarity() > best.baseRarity()) {
                    best = ore;
                }
            }
        }

        if (best == null) {
            OreDefinition base = BY_ID.get(nLayer.getDefaultOreId());
            return new RolledOre(base != null ? base : BY_ID.get("natura_stone"), OreVariant.NORMAL);
        }
        OreVariant variant = rollVariant(random, best.tier(), variantLuckMultiplier);
        return new RolledOre(best, variant);
    }

    public static RolledOre rollCaveOre(
            Random random,
            int depth,
            CaveType caveType,
            float caveOreLuck,
            float variantLuckMultiplier
    ) {
        MineLayer layer = MineLayer.sampleLayerAtDepth(depth, random);
        float effectiveLuck = caveOreLuck * caveType.getOreLuckBonus();
        OreDefinition best = null;

        for (OreDefinition ore : ROLLABLE_ORES) {
            boolean eligible;
            double adjustedRarity = ore.baseRarity();

            if (caveType == CaveType.NORMAL) {
                eligible = !ore.isCaveExclusive() && ore.layers().contains(layer);
            } else if (caveType == CaveType.GILDED) {
                if (ore.exclusiveCaves().contains(CaveType.GILDED)) {
                    eligible = true;
                } else if (!ore.isCaveExclusive() && ore.tier().ordinal() >= OreTier.EXOTIC.ordinal()) {
                    eligible = true;
                    adjustedRarity = ore.baseRarity() / 2.5;
                } else {
                    eligible = false;
                }
            } else {
                // Frozen, Geode, Prismatic: strictly cave exclusives only!
                eligible = ore.exclusiveCaves().contains(caveType);
            }

            if (!eligible) continue;

            double chance = Math.min(0.75, effectiveLuck / adjustedRarity);
            if (random.nextDouble() < chance) {
                if (best == null || ore.baseRarity() > best.baseRarity()) {
                    best = ore;
                }
            }
        }

        if (best == null) {
            return new RolledOre(getCaveBaseBlock(caveType, layer), OreVariant.NORMAL);
        }
        OreVariant variant = rollVariant(random, best.tier(), variantLuckMultiplier * caveType.getVariantLuckBonus());
        return new RolledOre(best, variant);
    }

    public static OreVariant rollVariant(Random random, OreTier tier, float variantLuckMultiplier) {
        int ionizedRarity = tier.getIonizedRarity();
        if (ionizedRarity <= 0) return OreVariant.NORMAL;

        double ionizedChance = Math.min(0.75, variantLuckMultiplier / ionizedRarity);
        if (random.nextDouble() < ionizedChance) {
            if (random.nextInt(OreTier.SPECTRAL_MULTIPLIER) == 0) {
                return OreVariant.SPECTRAL;
            }
            return OreVariant.IONIZED;
        }
        return OreVariant.NORMAL;
    }
}
