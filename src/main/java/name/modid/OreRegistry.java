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
 * Central registry of all mineable layers and ores, supporting multi-layer pools,
 * special/Gilded caves, order-independent RNG rolling, and Ionized/Spectral variants.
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
            Set<CaveType> exclusiveCaves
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

        // Ordered rarest -> most common for clean HUD & Encyclopedia display
        register("singularity", "Singularity", ModBlocks.SINGULARITY, OreTier.ENIGMATIC, 150_000.0, 0xFFFFD728,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class));
        register("lunaris", "Lunaris", ModBlocks.LUNARIS, OreTier.TRANSCENDENT, 50_000.0, 0xFF64FFFF,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class));
        register("astral_prism", "Astral Prism", ModBlocks.ASTRAL_PRISM, OreTier.EXQUISITE, 18_000.0, 0xFFFF557D,
                EnumSet.of(MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class));
        register("ultranium", "Ultranium", ModBlocks.ULTRANIUM, OreTier.EXOTIC, 6_500.0, 0xFFAA00FF,
                EnumSet.of(MineLayer.MOON_STONE, MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class));
        register("gilded_relic", "Gilded Relic", ModBlocks.GILDED_RELIC, OreTier.EXOTIC, 900.0, 0xFFFFCC33,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GILDED));

        register("void_opal", "Void Opal", ModBlocks.VOID_OPAL, OreTier.MYTHIC, 3_200.0, 0xFF9646FF,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class));
        register("nebulite", "Nebulite", ModBlocks.NEBULITE, OreTier.MYTHIC, 2_200.0, 0xFFEB4BE1,
                EnumSet.of(MineLayer.MOON_CORE, MineLayer.ROCC), EnumSet.noneOf(CaveType.class));
        register("aetherium", "Aetherium", ModBlocks.AETHERIUM, OreTier.SURREAL, 950.0, 0xFF4BF5DC,
                EnumSet.of(MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class));
        register("eclipse_shard", "Eclipse Shard", ModBlocks.ECLIPSE_SHARD, OreTier.MASTER, 380.0, 0xFFFF8723,
                EnumSet.of(MineLayer.MOON_MANTLE, MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class));

        register("celestium", "Celestium", ModBlocks.CELESTIUM, OreTier.RARE, 140.0, 0xFF468CFF,
                EnumSet.of(MineLayer.MOON_MANTLE, MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class));
        register("geode_crystal", "Geode Crystal", ModBlocks.GEODE_CRYSTAL, OreTier.RARE, 65.0, 0xFFB95FFF,
                EnumSet.noneOf(MineLayer.class), EnumSet.of(CaveType.GEODE, CaveType.PRISMATIC));
        register("moon_quartz", "Moon Quartz", ModBlocks.MOON_QUARTZ, OreTier.UNCOMMON, 55.0, 0xFFEBE1F5,
                EnumSet.of(MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class));
        register("selenite", "Selenite", ModBlocks.SELENITE, OreTier.UNCOMMON, 32.0, 0xFFDCEEF8,
                EnumSet.of(MineLayer.MOON_STONE, MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class));

        register("lunarite", "Lunarite", ModBlocks.LUNARITE, OreTier.COMMON, 12.0, 0xFF87CEEB,
                EnumSet.of(MineLayer.MOON_STONE), EnumSet.noneOf(CaveType.class));
        register("garnet", "Garnet", ModBlocks.GARNET, OreTier.COMMON, 6.0, 0xFFCC4444,
                EnumSet.of(MineLayer.MOON_STONE, MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class));

        // Layer blocks
        register("moon_stone", "Moon Stone", ModBlocks.MOON_STONE, OreTier.LAYER, 1.0, 0xFFCCCCCC,
                EnumSet.of(MineLayer.MOON_STONE), EnumSet.noneOf(CaveType.class));
        register("moon_mantle", "Moon Mantle", ModBlocks.MOON_MANTLE, OreTier.LAYER, 1.0, 0xFF7A88B8,
                EnumSet.of(MineLayer.MOON_MANTLE), EnumSet.noneOf(CaveType.class));
        register("moon_core", "Moon Core", ModBlocks.MOON_CORE, OreTier.LAYER, 1.0, 0xFFD06878,
                EnumSet.of(MineLayer.MOON_CORE), EnumSet.noneOf(CaveType.class));
        register("rocc", "Rocc", ModBlocks.ROCC, OreTier.LAYER, 1.0, 0xFF8866CC,
                EnumSet.of(MineLayer.ROCC), EnumSet.noneOf(CaveType.class));
    }

    private static void register(
            String id,
            String displayName,
            RngOreBlock block,
            OreTier tier,
            double baseRarity,
            int hudColor,
            Set<MineLayer> layers,
            Set<CaveType> exclusiveCaves
    ) {
        OreDefinition def = new OreDefinition(id, displayName, block, tier, baseRarity, hudColor, layers, exclusiveCaves);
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

    public static Collection<OreDefinition> getAll() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    /**
     * Rolls an ore + variant for a normal exposed block at the given depth.
     */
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
     * Rolls an ore + variant for a cave wall block using Cave Ore Luck and CaveType rules.
     * Gilded Caves can spawn ores from ALL layers with a 2.5x rarity reduction.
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
                // Thematic cave boosts
                if (caveType == CaveType.FROZEN && (ore.id().equals("selenite") || ore.id().equals("aetherium"))) {
                    adjustedRarity *= 0.45;
                } else if (caveType == CaveType.GEODE && (ore.id().equals("garnet") || ore.id().equals("celestium"))) {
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
            return new RolledOre(getLayerDefault(layer), OreVariant.NORMAL);
        }
        OreVariant variant = rollVariant(random, best.tier(), variantLuckMultiplier * caveType.getVariantLuckBonus());
        return new RolledOre(best, variant);
    }

    /**
     * Official REx Ionized & Spectral variant roll:
     * 1) Roll Ionized using the tier's official multiplier.
     * 2) If Ionized succeeds, roll a fixed 1/15 chance for Spectral.
     */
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
