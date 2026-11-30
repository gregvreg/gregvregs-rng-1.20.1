package name.modid;

import net.minecraft.util.Formatting;
import net.minecraft.util.math.random.Random;

/**
 * Cave types inspired by REx: Reincarnated.
 * Each special cave has its own dedicated base wall block (e.g. Frozen Ice for Frozen Caves),
 * exclusive ores, and luck/variant multipliers.
 */
public enum CaveType {
    NORMAL("Normal Cave", null, 1.0, 1.5f, 1.0f, Formatting.GRAY, 0xFFAAAAAA, 4, 6),
    FROZEN("Frozen Cave", "frozen_ice", 5.0, 2.0f, 1.3f, Formatting.AQUA, 0xFF88DDFF, 5, 7),
    GEODE("Geode Cave", "geode_stone", 8.0, 2.5f, 1.5f, Formatting.LIGHT_PURPLE, 0xFFCC77FF, 5, 7),
    PRISMATIC("Prismatic Cave", "prismatic_stone", 15.0, 3.0f, 2.75f, Formatting.LIGHT_PURPLE, 0xFFFF77EE, 5, 8),
    GILDED("Gilded Cave", "gilded_stone", 65.0, 4.0f, 2.2f, Formatting.GOLD, 0xFFFFCC33, 6, 8);

    private final String displayName;
    private final String baseWallOreId; // null -> uses current layer's default block
    private final double baseRarity;
    private final float oreLuckBonus;
    private final float variantLuckBonus;
    private final Formatting formatting;
    private final int bannerColor;
    private final int minRadius;
    private final int maxRadius;

    CaveType(
            String displayName,
            String baseWallOreId,
            double baseRarity,
            float oreLuckBonus,
            float variantLuckBonus,
            Formatting formatting,
            int bannerColor,
            int minRadius,
            int maxRadius
    ) {
        this.displayName = displayName;
        this.baseWallOreId = baseWallOreId;
        this.baseRarity = baseRarity;
        this.oreLuckBonus = oreLuckBonus;
        this.variantLuckBonus = variantLuckBonus;
        this.formatting = formatting;
        this.bannerColor = bannerColor;
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
    }

    public String getDisplayName() { return displayName; }
    public String getBaseWallOreId() { return baseWallOreId; }
    public double getBaseRarity() { return baseRarity; }
    public float getOreLuckBonus() { return oreLuckBonus; }
    public float getVariantLuckBonus() { return variantLuckBonus; }
    public Formatting getFormatting() { return formatting; }
    public int getBannerColor() { return bannerColor; }
    public int getMinRadius() { return minRadius; }
    public int getMaxRadius() { return maxRadius; }

    public static CaveType rollCaveType(Random random, float caveTypeLuck) {
        CaveType best = null;
        for (CaveType type : values()) {
            if (type == NORMAL) continue;
            double chance = Math.min(0.85, caveTypeLuck / type.baseRarity);
            if (random.nextDouble() < chance) {
                if (best == null || type.baseRarity > best.baseRarity) {
                    best = type;
                }
            }
        }
        return best != null ? best : NORMAL;
    }
}
