package name.modid;

import net.fabricmc.api.ClientModInitializer;

public class GregvregsRngClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ClientOreCache.register();
		HudOverlay.register();
		ModKeybinds.register();
	}
}