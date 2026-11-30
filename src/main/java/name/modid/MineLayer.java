package name.modid;

import net.minecraft.util.math.random.Random;

/**
 * Extended vertical mining layers inside Luna Refuge (573m total depth: Y=62 down to Y=-511)
 * with smooth 20m transition zones between adjacent layers.
 */
public enum MineLayer {
    MOON_STONE("moon_stone", "Moon Stone", 0, 139, 0xFFCCCCCC),
    MOON_MANTLE("moon_mantle", "Moon Mantle", 140, 279, 0xFF7A88B8),
    MOON_CORE("moon_core", "Moon Core", 280, 429, 0xFFD06878),
    ROCC("rocc", "Rocc", 430, 573, 0xFF8866CC);

    private static final int TRANSITION_HALF_WIDTH = 10;

    private final String defaultOreId;
    private final String displayName;
    private final int minDepth;
    private final int maxDepth;
    private final int color;

    MineLayer(String defaultOreId, String displayName, int minDepth, int maxDepth, int color) {
        this.defaultOreId = defaultOreId;
        this.displayName = displayName;
        this.minDepth = minDepth;
        this.maxDepth = maxDepth;
        this.color = color;
    }

    public String getDefaultOreId() {
        return defaultOreId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMinDepth() {
        return minDepth;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public int getColor() {
        return color;
    }

    public static int depthFromY(int y) {
        return Math.max(0, RngMiningListener.SURFACE_Y - y);
    }

    public static MineLayer atDepth(int depth) {
        for (MineLayer layer : values()) {
            if (depth >= layer.minDepth && depth <= layer.maxDepth) {
                return layer;
            }
        }
        return depth < 0 ? MOON_STONE : ROCC;
    }

    public static MineLayer sampleLayerAtDepth(int depth, Random random) {
        MineLayer[] layers = values();
        for (int i = 0; i < layers.length - 1; i++) {
            int boundary = layers[i].maxDepth + 1;
            int dist = depth - boundary;
            if (dist >= -TRANSITION_HALF_WIDTH && dist < TRANSITION_HALF_WIDTH) {
                double lowerChance = (dist + TRANSITION_HALF_WIDTH + 0.5) / (TRANSITION_HALF_WIDTH * 2.0);
                return random.nextDouble() < lowerChance ? layers[i + 1] : layers[i];
            }
        }
        return atDepth(depth);
    }
}
