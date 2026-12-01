package name.modid;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

/**
 * Custom REx: Reincarnated tier spawn sound events (Exotic -> Zenith).
 */
public class ModSounds {

    public static final SoundEvent SPAWN_EXOTIC = register("spawn_exotic");
    public static final SoundEvent SPAWN_EXQUISITE = register("spawn_exquisite");
    public static final SoundEvent SPAWN_TRANSCENDENT = register("spawn_transcendent");
    public static final SoundEvent SPAWN_ENIGMATIC = register("spawn_enigmatic");
    public static final SoundEvent SPAWN_UNFATHOMABLE = register("spawn_unfathomable");
    public static final SoundEvent SPAWN_OTHERWORLDLY = register("spawn_otherworldly");
    public static final SoundEvent SPAWN_IMAGINARY = register("spawn_imaginary");
    public static final SoundEvent SPAWN_ZENITH = register("spawn_zenith");

    private static SoundEvent register(String name) {
        Identifier id = new Identifier(GregvregsRng.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void init() {
        // Static fields register on class load
    }
}
