package name.modid;

import net.minecraft.util.Formatting;
import net.minecraft.util.StringIdentifiable;

/**
 * Ore variants inspired by REx: Reincarnated (Normal, Ionized, Spectral).
 */
public enum OreVariant implements StringIdentifiable {
    NORMAL("normal", "", 0xFFFFFFFF, Formatting.WHITE),
    IONIZED("ionized", "Ionized", 0xFF55FFFF, Formatting.AQUA),
    SPECTRAL("spectral", "Spectral", 0xFFFF55FF, Formatting.LIGHT_PURPLE);

    private final String id;
    private final String displayName;
    private final int color;
    private final Formatting formatting;

    OreVariant(String id, String displayName, int color, Formatting formatting) {
        this.id = id;
        this.displayName = displayName;
        this.color = color;
        this.formatting = formatting;
    }

    @Override
    public String asString() {
        return id;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getColor() {
        return color;
    }

    public Formatting getFormatting() {
        return formatting;
    }

    public String storageKey(String oreId) {
        return this == NORMAL ? oreId : oreId + "#" + id;
    }
}
