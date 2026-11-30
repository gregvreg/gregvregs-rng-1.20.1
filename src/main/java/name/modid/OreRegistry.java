package name.modid;

import net.minecraft.block.Block;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Central registry of all 43 mineable blocks (4 layers, 4 cave base walls, 35 ores)
 * spanning Common -> Zenith tiers, multi-layer pools, cave exclusives, and Ionized/Spectral variants.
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
            boolean caveBaseBlock
    ) {
        public boolean isProtected() {
            return tier.isProtectedOre();
        }

        public boolean isCaveExclusive() {
            return !exclusiveCaves.isEmpty();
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

        // === ZENITH -> EXOTIC (Protected Ores) ===
        register("zenith_core", "Zenith Core", ModBlocks.ZENITH_CORE, OreTier.ZENITH, 2_500_000.0, 0xFF41FFD7,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class), false);
        register("event_horizon", "Event Horizon", ModBlocks.EVENT_HORIZON, OreTier.UNFATHOMABLE, 750_000.0, 0xFFFF2D73,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class), false);
        register("singularity", "Singularity", ModBlocks.SINGULARITY, OreTier.ENIGMATIC, 280_000.0, 0xFFFFD728,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class), false);
        register("lunaris", "Lunaris", ModBlocks.LUNARIS, OreTier.TRANSCENDENT, 95_000.0, 0xFF64FFFF,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class), false);
        register("supernova", "Supernova", ModBlocks.SUPERNOVA, OreTier.TRANSCENDENT, 85_000.0, 0xFFFFA523,
                EnumSet.of(MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class), false);
        register("aurelia", "Aurelia", ModBlocks.AURELIA, OreTier.TRANSCENDENT, 12_000.0, 0xFFFFEB5F,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GILDED), false);
        register("astral_prism", "Astral Prism", ModBlocks.ASTRAL_PRISM, OreTier.EXQUISITE, 28_000.0, 0xFFFF557D,
                EnumSet.of(MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class), false);
        register("chrono_crystal", "Chrono Crystal", ModBlocks.CHRONO_CRYSTAL, OreTier.EXOTIC, 22_000.0, 0xFF5AFFAF,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class), false);
        register("ultranium", "Ultranium", ModBlocks.ULTRANIUM, OreTier.EXOTIC, 12_000.0, 0xFFAA00FF,
                EnumSet.of(MineLayer.MOON_STONE, MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class), false);
        register("prismara", "Prismara", ModBlocks.PRISMARA, OreTier.EXOTIC, 3_500.0, 0xFF64FFDC,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.PRISMATIC), false);
        register("gilded_relic", "Gilded Relic", ModBlocks.GILDED_RELIC, OreTier.EXOTIC, 1_400.0, 0xFFFFCC33,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GILDED), false);

        // === MYTHIC -> SURREAL ===
        register("void_opal", "Void Opal", ModBlocks.VOID_OPAL, OreTier.MYTHIC, 6_000.0, 0xFF9646FF,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class), false);
        register("lunar_amethyst", "Lunar Amethyst", ModBlocks.LUNAR_AMETHYST, OreTier.MYTHIC, 5_500.0, 0xFFC35AFF,
                EnumSet.of(MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class), false);
        register("nebulite", "Nebulite", ModBlocks.NEBULITE, OreTier.MYTHIC, 4_200.0, 0xFFEB4BE1,
                EnumSet.of(MineLayer.MOON_CORE, MineLayer.ROCC), EnumSet.noneOf(CaveType.class), false);
        register("glacier_heart", "Glacier Heart", ModBlocks.GLACIER_HEART, OreTier.MYTHIC, 1_800.0, 0xFF19F5FF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.FROZEN), false);
        register("solaris", "Solaris", ModBlocks.SOLARIS, OreTier.SURREAL, 1_800.0, 0xFFFFC32D,
                EnumSet.of(MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class), false);
        register("aetherium", "Aetherium", ModBlocks.AETHERIUM, OreTier.SURREAL, 1_200.0, 0xFF4BF5DC,
                EnumSet.of(MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class), false);
        register("amethyst_core", "Amethyst Core", ModBlocks.AMETHYST_CORE, OreTier.SURREAL, 650.0, 0xFFEB69FF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GEODE), false);

        // === MASTER -> RARE ===
        register("abyssal_shard", "Abyssal Shard", ModBlocks.ABYSSAL_SHARD, OreTier.MASTER, 750.0, 0xFF23B9D7,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class), false);
        register("eclipse_shard", "Eclipse Shard", ModBlocks.ECLIPSE_SHARD, OreTier.MASTER, 650.0, 0xFFFF8723,
                EnumSet.of(MineLayer.MOON_MANTLE, MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class), false);
        register("starlight_quartz", "Starlight Quartz", ModBlocks.STARLIGHT_QUARTZ, OreTier.MASTER, 380.0, 0xFFFFEE91,
                EnumSet.of(MineLayer.MOON_STONE), EnumSet.noneOf(CaveType.class), false);
        register("chroma_shard", "Chroma Shard", ModBlocks.CHROMA_SHARD, OreTier.MASTER, 260.0, 0xFFFF5FD7,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.PRISMATIC), false);
        register("pyroclast", "Pyroclast", ModBlocks.PYROCLAST, OreTier.RARE, 260.0, 0xFFFF3755,
                EnumSet.of(MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class), false);
        register("celestium", "Celestium", ModBlocks.CELESTIUM, OreTier.RARE, 220.0, 0xFF46A5FF,
                EnumSet.of(MineLayer.MOON_MANTLE, MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class), false);
        register("dark_rocc_gem", "Dark Rocc Gem", ModBlocks.DARK_ROCC_GEM, OreTier.RARE, 150.0, 0xFF734BB9,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class), false);
        register("crater_opal", "Crater Opal", ModBlocks.CRATER_OPAL, OreTier.RARE, 130.0, 0xFF91EBC3,
                EnumSet.of(MineLayer.MOON_STONE), EnumSet.noneOf(CaveType.class), false);
        register("geode_crystal", "Geode Crystal", ModBlocks.GEODE_CRYSTAL, OreTier.RARE, 85.0, 0xFFB95FFF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GEODE, CaveType.PRISMATIC), false);

        // === UNCOMMON -> COMMON ===
        register("cobalt_dust", "Cobalt Dust", ModBlocks.COBALT_DUST, OreTier.UNCOMMON, 90.0, 0xFF3773F5,
                EnumSet.of(MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class), false);
        register("magma_crystal", "Magma Crystal", ModBlocks.MAGMA_CRYSTAL, OreTier.UNCOMMON, 85.0, 0xFFFF5F28,
                EnumSet.of(MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class), false);
        register("selenite", "Selenite", ModBlocks.SELENITE, OreTier.UNCOMMON, 55.0, 0xFFDCEEF8,
                EnumSet.of(MineLayer.MOON_STONE, MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class), false);
        register("moon_quartz", "Moon Quartz", ModBlocks.MOON_QUARTZ, OreTier.UNCOMMON, 45.0, 0xFFEBE1F5,
                EnumSet.of(MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class), false);
        register("frostbite", "Frostbite", ModBlocks.FROSTBITE, OreTier.UNCOMMON, 32.0, 0xFF37B9FF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.FROZEN), false);
        register("moon_iron", "Moon Iron", ModBlocks.MOON_IRON, OreTier.COMMON, 28.0, 0xFFC3C6D0,
                EnumSet.of(MineLayer.MOON_STONE), EnumSet.noneOf(CaveType.class), false);
        register("lunarite", "Lunarite", ModBlocks.LUNARITE, OreTier.COMMON, 14.0, 0xFF87CEEB,
                EnumSet.of(MineLayer.MOON_STONE), EnumSet.noneOf(CaveType.class), false);
        register("garnet", "Garnet", ModBlocks.GARNET, OreTier.COMMON, 6.0, 0xFFCC4444,
                EnumSet.of(MineLayer.MOON_STONE, MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class), false);

        // === CAVE BASE WALL BLOCKS ===
        register("frozen_ice", "Frozen Ice", ModBlocks.FROZEN_ICE, OreTier.LAYER, 1.0, 0xFF9ECCE8,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.FROZEN), true);
        register("geode_stone", "Geode Stone", ModBlocks.GEODE_STONE, OreTier.LAYER, 1.0, 0xFF7B52A8,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GEODE), true);
        register("prismatic_stone", "Prismatic Stone", ModBlocks.PRISMATIC_STONE, OreTier.LAYER, 1.0, 0xFF7870B8,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.PRISMATIC), true);
        register("gilded_stone", "Gilded Stone", ModBlocks.GILDED_STONE, OreTier.LAYER, 1.0, 0xFFE0B44A,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GILDED), true);

        // === LAYER BLOCKS ===
        register("moon_stone", "Moon Stone", ModBlocks.MOON_STONE, OreTier.LAYER, 1.0, 0xFFCCCCCC,
                EnumSet.of(MineLayer.MOON_STONE), EnumSet.noneOf(CaveType.class), false);
        register("moon_mantle", "Moon Mantle", ModBlocks.MOON_MANTLE, OreTier.LAYER, 1.0, 0xFF7A88B8,
                EnumSet.of(MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class), false);
        register("moon_core", "Moon Core", ModBlocks.MOON_CORE, OreTier.LAYER, 1.0, 0xFFD06878,
                EnumSet.of(MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class), false);
        register("rocc", "Rocc", ModBlocks.ROCC, OreTier.LAYER, 1.0, 0xFF8866CC,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class), false);
    }

    private static void register(
            String id,
            String displayName,
            RngOreBlock block,
            OreTier tier,
            double baseRarity,
            int hudColor,
            Set<MineLayer> layers,
            Set<CaveType> exclusiveCaves,
            boolean caveBaseBlock
    ) {
        OreDefinition def = new OreDefinition(id, displayName, block, tier, baseRarity, hudColor, layers, exclusiveCaves, caveBaseBlock);
        BY_ID.put(id, def);
        BY_BLOCK.put(block, def);
        if (tier != OreTier.LAYER) {
            ROLLABLE_ORES.add(def);
        }
    }

    public static OreDefinition getById(String id) {
        return BY_ID.get(id);
    }

    public static OreDefinition getByBlock(Block block) {
        return BY_BLOCK.get(block);
    }

    public static OreDefinition getLayerDefault(MineLayer layer) {
        return BY_ID.get(layer.getDefaultOreId());
    }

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

    /**
     * Rolls an ore for a cave wall block.
     * If no ore rolls, returns the CaveType's dedicated base wall block (e.g. Frozen Ice for Frozen Caves)!
     */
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

            if (ore.isCaveExclusive()) {
                eligible = ore.exclusiveCaves().contains(caveType);
            } else if (caveType == CaveType.GILDED) {
                eligible = true;
                adjustedRarity = ore.baseRarity() / 2.5;
            } else {
                eligible = ore.layers().contains(layer);
                if (caveType == CaveType.FROZEN && (ore.id().equals("selenite") || ore.id().equals("aetherium"))) {
                    adjustedRarity *= 0.45;
                } else if (caveType == CaveType.GEODE && (ore.id().equals("garnet") || ore.id().equals("celestium") || ore.id().equals("lunar_amethyst"))) {
                    adjustedRarity *= 0.45;
                } else if (caveType == CaveType.PRISMATIC && (ore.id().equals("astral_prism") || ore.id().equals("nebulite"))) {
                    adjustedRarity *= 0.50;
                }
            }

            if (!eligible) continue;

            double chance = Math.min(0.85, effectiveLuck / adjustedRarity);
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
