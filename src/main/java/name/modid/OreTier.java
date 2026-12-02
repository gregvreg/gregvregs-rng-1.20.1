package name.modid;

import net.minecraft.util.Formatting;

/**
 * Official REx: Reincarnated rarity tiers, Ionized/Spectral multipliers,
 * protection flags, and Universal Spawn Messages (Exotic+).
 */
public enum OreTier {
    LAYER("Layer", 0xFFCCCCCC, Formatting.GRAY, false, 0, null),
    COMMON("Common", 0xFFFFFFFF, Formatting.WHITE, false, 110, null),
    UNCOMMON("Uncommon", 0xFF55FF55, Formatting.GREEN, false, 100, null),
    RARE("Rare", 0xFF5555FF, Formatting.BLUE, false, 90, null),
    MASTER("Master", 0xFF00AAAA, Formatting.DARK_AQUA, false, 80, null),
    SURREAL("Surreal", 0xFFFFAA00, Formatting.GOLD, false, 70, null),
    MYTHIC("Mythic", 0xFFFF55FF, Formatting.LIGHT_PURPLE, false, 60, null),
    EXOTIC("Exotic", 0xFFF6C940, Formatting.GOLD, true, 50, "A chill goes down your spine..."),
    EXQUISITE("Exquisite", 0xFFFF5555, Formatting.RED, true, 45, "Your heart skips a beat..."),
    TRANSCENDENT("Transcendent", 0xFF55FFFF, Formatting.AQUA, true, 40, "You hear a ringing in your ears..."),
    ENIGMATIC("Enigmatic", 0xFFCDF600, Formatting.YELLOW, true, 30, "Your vision begins to blur..."),
    UNFATHOMABLE("Unfathomable", 0xFFFF3355, Formatting.DARK_RED, true, 20, "The ground shakes below your feet..."),
    OTHERWORLDLY("Otherworldly", 0xFFFFFF55, Formatting.YELLOW, true, 15, "Reality warps around the depths..."),
    ZENITH("Zenith", 0xFF00FFAA, Formatting.AQUA, true, 12, "The cosmos fractures in blinding light..."),
    IMAGINARY("Imaginary", 0xFFFF88CC, Formatting.LIGHT_PURPLE, true, 10, "Something impossible takes shape in the dark...");

    public static final int SPECTRAL_MULTIPLIER = 15;

    private final String displayName;
    private final int color;
    private final Formatting chatFormatting;
    private final boolean protectedOre;
    private final int ionizedRarity;
    private final String defaultSpawnMessage;

    OreTier(
            String displayName,
            int color,
            Formatting chatFormatting,
            boolean protectedOre,
            int ionizedRarity,
            String defaultSpawnMessage
    ) {
        this.displayName = displayName;
        this.color = color;
        this.chatFormatting = chatFormatting;
        this.protectedOre = protectedOre;
        this.ionizedRarity = ionizedRarity;
        this.defaultSpawnMessage = defaultSpawnMessage;
    }

    public String getDisplayName() { return displayName; }
    public int getColor() { return color; }
    public Formatting getChatFormatting() { return chatFormatting; }
    public boolean isProtectedOre() { return protectedOre; }
    public int getIonizedRarity() { return ionizedRarity; }
    public int getSpectralRarity() { return ionizedRarity * SPECTRAL_MULTIPLIER; }
    public String getDefaultSpawnMessage() { return defaultSpawnMessage; }

    public boolean hasSpawnAnnouncement() {
        return this.ordinal() >= EXOTIC.ordinal();
    }
}
