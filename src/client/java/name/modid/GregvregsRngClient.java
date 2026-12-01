package name.modid;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

public class GregvregsRngClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ClientOreCache.register();
		HudOverlay.register();
		ModKeybinds.register();
		ItemTeleport.clientOpenWorldSelect = () -> MinecraftClient.getInstance().setScreen(new WorldSelectScreen());
		ItemGuidebook.clientOpenGuidebook = () -> MinecraftClient.getInstance().setScreen(new GuidebookScreen());
		for (Block block : ModBlocks.getExotic3DBlocks()) {
			BlockRenderLayerMap.INSTANCE.putBlock(block, RenderLayer.getTranslucent());
		}
		BlockEntityRendererFactories.register(
				ModBlockEntities.RARE_ORE_ENTITY,
				RareOreBlockEntityRenderer::new
		);
	}
}