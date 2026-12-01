package name.modid;

import net.minecraft.util.math.random.Random;

/**
 * World 1: Natura — 9 authentic REx: Reincarnated layers spanning 1,260m (Y=62 down to Y=-1199)
 * (~140m per layer) with smooth 20m transition blending between adjacent layers.
 */
public enum NaturaLayer {
    STONE("Stone", 0, 139, "natura_stone", 0xFF9EA4AB),
    BASALT("Basalt", 140, 279, "natura_basalt", 0xFF5D6370),
    GRANITE("Granite", 280, 419, "natura_granite", 0xFFC2826E),
    DIORITE("Diorite", 420, 559, "natura_diorite", 0xFFDCE0E8),
    OBSIDIAN("Obsidian", 560, 699, "natura_obsidian", 0xFF6B4BA8),
    MARBLE("Marble", 700, 839, "natura_marble", 0xFFF2F4FA),
    MANTLE("Mantle", 840, 979, "natura_mantle", 0xFFD95F38),
    OUTER_CORE("Outer Core", 980, 1119, "natura_outer_core", 0xFFFF8833),
    INNER_CORE("Inner Core", 1120, 1261, "natura_inner_core", 0xFFFFCC44);

    public static final int TRANSITION_HALF_BAND = 10; // 20m smooth blend zone

    private final String displayName;
    private final int minDepth;
    private final int maxDepth;
    private final String defaultOreId;
    private final int color;

    NaturaLayer(String displayName, int minDepth, int maxDepth, String defaultOreId, int color) {
        this.displayName = displayName;
        this.minDepth = minDepth;
        this.maxDepth = maxDepth;
        this.defaultOreId = defaultOreId;
        this.color = color;
    }

    public String getDisplayName() { return displayName; }
    public int getMinDepth() { return minDepth; }
    public int getMaxDepth() { return maxDepth; }
    public String getDefaultOreId() { return defaultOreId; }
    public int getColor() { return color; }

    public static NaturaLayer atDepth(int depth) {
        int clamped = Math.max(0, depth);
        for (NaturaLayer layer : values()) {
            if (clamped >= layer.minDepth && clamped <= layer.maxDepth) {
                return layer;
            }
        }
        return INNER_CORE;
    }

    public static NaturaLayer sampleLayerAtDepth(int depth, Random random) {
        NaturaLayer primary = atDepth(depth);
        NaturaLayer[] all = values();
        int idx = primary.ordinal();

        if (idx + 1 < all.length) {
            int boundary = primary.maxDepth + 1;
            int dist = boundary - depth;
            if (dist >= 1 && dist <= TRANSITION_HALF_BAND) {
                float pNext = 0.5f * (1.0f - (dist / (float) (TRANSITION_HALF_BAND + 1)));
                if (random.nextFloat() < pNext) return all[idx + 1];
            }
        }
        if (idx - 1 >= 0) {
            int dist = depth - primary.minDepth;
            if (dist >= 0 && dist < TRANSITION_HALF_BAND) {
                float pPrev = 0.5f * (1.0f - ((dist + 1) / (float) (TRANSITION_HALF_BAND + 1)));
                if (random.nextFloat() < pPrev) return all[idx - 1];
            }
        }
        return primary;
    }
}
