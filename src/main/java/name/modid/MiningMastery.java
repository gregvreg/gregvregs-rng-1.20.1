package name.modid;

/**
 * Permanent Mining Mastery Progression System.
 * As players excavate blocks in Natura and Luna Refuge, they automatically climb
 * through 7 Mastery Ranks that grant permanent Layer Luck, Cave Luck & Variant Luck!
 */
public enum MiningMastery {
    NOVICE("Novice Miner", "§7", 0L, 1.00f, 1.00f, 1.00f),
    PROSPECTOR("Prospector", "§a", 500L, 1.05f, 1.00f, 1.00f),
    GEOLOGIST("Deep Geologist", "§b", 2_500L, 1.10f, 1.05f, 1.00f),
    EXCAVATOR("Relic Excavator", "§9", 10_000L, 1.16f, 1.10f, 1.05f),
    VOIDWALKER("Abyssal Voidwalker", "§5", 35_000L, 1.24f, 1.18f, 1.10f),
    SOVEREIGN("Cosmic Sovereign", "§6", 100_000L, 1.35f, 1.26f, 1.18f),
    ZENITH("Zenith Ascendant", "§d§l", 250_000L, 1.50f, 1.35f, 1.25f);

    public final String title;
    public final String colorCode;
    public final long requiredBlocks;
    public final float layerLuckMult;
    public final float caveLuckMult;
    public final float variantLuckMult;

    MiningMastery(String title, String colorCode, long requiredBlocks,
                  float layerLuckMult, float caveLuckMult, float variantLuckMult) {
        this.title = title;
        this.colorCode = colorCode;
        this.requiredBlocks = requiredBlocks;
        this.layerLuckMult = layerLuckMult;
        this.caveLuckMult = caveLuckMult;
        this.variantLuckMult = variantLuckMult;
    }

    public static MiningMastery forBlocks(long blocksMined) {
        MiningMastery current = NOVICE;
        for (MiningMastery rank : values()) {
            if (blocksMined >= rank.requiredBlocks) {
                current = rank;
            }
        }
        return current;
    }

    public MiningMastery nextRank() {
        MiningMastery[] all = values();
        int idx = this.ordinal() + 1;
        return idx < all.length ? all[idx] : null;
    }

    public float progressToNext(long blocksMined) {
        MiningMastery next = nextRank();
        if (next == null) return 1.0f;
        long span = Math.max(1L, next.requiredBlocks - this.requiredBlocks);
        return Math.max(0.0f, Math.min(1.0f, (float) (blocksMined - this.requiredBlocks) / (float) span));
    }

    public String formattedBonusSummary() {
        int lPct = Math.round((layerLuckMult - 1.0f) * 100f);
        int cPct = Math.round((caveLuckMult - 1.0f) * 100f);
        int vPct = Math.round((variantLuckMult - 1.0f) * 100f);
        return "+" + lPct + "% Layer  |  +" + cPct + "% Cave  |  +" + vPct + "% Variant";
    }
}
