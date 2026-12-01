package name.modid;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ModKeybinds {

    public static void register() {
        KeyBinding toggleHud = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.gregvregs_rng.toggle_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "Gregvregs RNG"
        ));

        KeyBinding openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.gregvregs_rng.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "Gregvregs RNG"
        ));

        KeyBinding openPortal = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.gregvregs_rng.open_portal",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                "Gregvregs RNG"
        ));

        KeyBinding openGuide = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.gregvregs_rng.open_guide",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "Gregvregs RNG"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHud.wasPressed()) {
                HudOverlay.visible = !HudOverlay.visible;
            }
            while (openMenu.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new RngMenuScreen());
                }
            }
            while (openPortal.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new WorldSelectScreen());
                }
            }
            while (openGuide.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new GuidebookScreen());
                }
            }
        });
    }
}