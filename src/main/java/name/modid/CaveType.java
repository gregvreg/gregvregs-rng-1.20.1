package name.modid;

import net.minecraft.util.Formatting;
import net.minecraft.util.math.random.Random;

/**
 * Cave types inspired by REx: Reincarnated.
 * Special caves replace normal caves according to their base rarity boosted by Cave Type Luck.
 */
public enum CaveType {
    NORMAL("Normal Cave", 1.0, 1.5f, 1.0f, Formatting.GRAY, 4, 6),
    FROZEN("Frozen Cave", 5.0, 2.0f, 1.25f, Formatting.AQUA, 5, 7),
    GEODE("Geode Cave", 8.0, 2.5f, 1.5f, Formatting.LIGHT_PURPLE, 4, 6),
    PRISMATIC("Prismatic Cave", 14.0, 3.0f, 2.75f, Formatting.LIGHT_PURPLE, 5, 7),
    GILDED("Gilded Cave", 60.0, 4.0f, 2.0f, Formatting.GOLD, 5, 8);

    private final String displayName;
    private final double baseRarity;
    private final float oreLuckBonus;
    private final float variantLuckBonus;
    private final Formatting formatting;
    private final int minRadius;
    private final int maxRadius;

    CaveType(
            String displayName,
            double baseRarity,
            float oreLuckBonus,
            float variantLuckBonus,
            Formatting formatting,
            int minRadius,
            int maxRadius
    ) {
        this.displayName = displayName;
        this.baseRarity = baseRarity;
        this.oreLuckBonus = oreLuckBonus;
        this.variantLuckBonus = variantLuckBonus;
        this.formatting = formatting;
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getBaseRarity() {
        return baseRarity;
    }

    public float getOreLuckBonus() {
        return oreLuckBonus;
    }

    public float getVariantLuckBonus() {
        return variantLuckBonus;
    }

    public Formatting getFormatting() {
        return formatting;
    }

    public int getMinRadius() {
        return minRadius;
    }

    public int getMaxRadius() {
        return maxRadius;
    }

    /**
     * Order-independent roll for special cave types; rarest passing cave wins.
     */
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
