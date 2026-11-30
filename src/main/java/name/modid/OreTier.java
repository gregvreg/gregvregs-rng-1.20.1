package name.modid;

import net.minecraft.util.Formatting;

/**
 * Rarity tiers from REx: Reincarnated, including official Ionized / Spectral multipliers
 * and protection flags.
 */
public enum OreTier {
    LAYER("Layer", 0xFFCCCCCC, Formatting.GRAY, false, 0),
    COMMON("Common", 0xFFFFFFFF, Formatting.WHITE, false, 110),
    UNCOMMON("Uncommon", 0xFF55FF55, Formatting.GREEN, false, 100),
    RARE("Rare", 0xFF5555FF, Formatting.BLUE, false, 90),
    MASTER("Master", 0xFF00AAAA, Formatting.DARK_AQUA, false, 80),
    SURREAL("Surreal", 0xFFFFAA00, Formatting.GOLD, false, 70),
    MYTHIC("Mythic", 0xFFFF55FF, Formatting.LIGHT_PURPLE, false, 60),
    EXOTIC("Exotic", 0xFFAA00FF, Formatting.DARK_PURPLE, true, 50),
    EXQUISITE("Exquisite", 0xFFFF5555, Formatting.RED, true, 45),
    TRANSCENDENT("Transcendent", 0xFF55FFFF, Formatting.AQUA, true, 40),
    ENIGMATIC("Enigmatic", 0xFFAA00AA, Formatting.DARK_PURPLE, true, 30),
    UNFATHOMABLE("Unfathomable", 0xFFAA0000, Formatting.DARK_RED, true, 20),
    OTHERWORLDLY("Otherworldly", 0xFFFFFF55, Formatting.YELLOW, true, 15),
    IMAGINARY("Imaginary", 0xFFFF88CC, Formatting.LIGHT_PURPLE, true, 15),
    ZENITH("Zenith", 0xFF00FFAA, Formatting.AQUA, true, 10);

    public static final int SPECTRAL_MULTIPLIER = 15;

    private final String displayName;
    private final int color;
    private final Formatting chatFormatting;
    private final boolean protectedOre;
    private final int ionizedRarity;

    OreTier(String displayName, int color, Formatting chatFormatting, boolean protectedOre, int ionizedRarity) {
        this.displayName = displayName;
        this.color = color;
        this.chatFormatting = chatFormatting;
        this.protectedOre = protectedOre;
        this.ionizedRarity = ionizedRarity;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getColor() {
        return color;
    }

    public Formatting getChatFormatting() {
        return chatFormatting;
    }

    public boolean isProtectedOre() {
        return protectedOre;
    }

    public int getIonizedRarity() {
        return ionizedRarity;
    }

    public int getSpectralRarity() {
        return ionizedRarity * SPECTRAL_MULTIPLIER;
    }
}
