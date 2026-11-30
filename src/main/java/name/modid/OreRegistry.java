package name.modid;

import net.minecraft.block.Block;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Central registry of mineable ores, their rarities, tiers, and order-independent RNG rolling.
 */
public class OreRegistry {

    public record OreDefinition(
            String id,
            String displayName,
            Block block,
            OreTier tier,
            double baseRarity,
            int hudColor
    ) {
        public boolean isProtected() {
            return tier.isProtectedOre();
        }
    }

    private static final Map<String, OreDefinition> BY_ID = new LinkedHashMap<>();
    private static final Map<Block, OreDefinition> BY_BLOCK = new HashMap<>();
    private static final List<OreDefinition> ROLLABLE_ORES = new ArrayList<>();
    private static OreDefinition defaultLayerOre;

    public static void registerOres() {
        BY_ID.clear();
        BY_BLOCK.clear();
        ROLLABLE_ORES.clear();

        // Listed from rarest to most common for display ordering in HUD
        register(new OreDefinition("ultranium", "Ultranium", ModBlocks.ULTRANIUM, OreTier.EXOTIC, 50.0, 0xFFAA00FF));
        register(new OreDefinition("garnet", "Garnet", ModBlocks.GARNET, OreTier.COMMON, 3.0, 0xFFCC4444));
        defaultLayerOre = register(new OreDefinition("moon_stone", "Moon Stone", ModBlocks.MOON_STONE, OreTier.LAYER, 1.0, 0xFFCCCCCC));
    }

    private static OreDefinition register(OreDefinition def) {
        BY_ID.put(def.id(), def);
        BY_BLOCK.put(def.block(), def);
        if (def.tier() != OreTier.LAYER) {
            ROLLABLE_ORES.add(def);
        }
        return def;
    }

    public static OreDefinition getById(String id) {
        return BY_ID.get(id);
    }

    public static OreDefinition getByBlock(Block block) {
        return BY_BLOCK.get(block);
    }

    public static boolean isMineableOre(Block block) {
        return BY_BLOCK.containsKey(block);
    }

    public static Collection<OreDefinition> getAll() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    public static OreDefinition getDefaultLayerOre() {
        return defaultLayerOre;
    }

    /**
     * Order-independent roll: every candidate ore is tested independently with
     * P = min(1.0, layerLuck / baseRarity). If multiple ores succeed on the same block,
     * the rarest one (highest baseRarity) wins so common ores never overwrite rare rolls.
     */
    public static OreDefinition rollLayerOre(Random random, float layerLuck) {
        OreDefinition best = null;
        for (OreDefinition ore : ROLLABLE_ORES) {
            double chance = Math.min(1.0, layerLuck / ore.baseRarity());
            if (random.nextDouble() < chance) {
                if (best == null || ore.baseRarity() > best.baseRarity()) {
                    best = ore;
                }
            }
        }
        return best != null ? best : defaultLayerOre;
    }
}
