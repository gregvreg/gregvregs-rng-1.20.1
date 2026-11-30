package name.modid;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

public class GregvregsRngClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ClientOreCache.register();
		HudOverlay.register();
		ModKeybinds.register();
		BlockEntityRendererFactories.register(
				ModBlockEntities.RARE_ORE_ENTITY,
				RareOreBlockEntityRenderer::new
		);
	}
}