package name.modid;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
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

		// Register per-ore unique Ionized & Spectral block & item color providers!
		for (OreRegistry.OreDefinition def : OreRegistry.getAll()) {
			final OreRegistry.OreDefinition oreDef = def;
			ColorProviderRegistry.BLOCK.register((state, world, pos, tintIndex) -> {
				OreVariant v = RngOreBlock.getVariant(state);
				return RngOreBlock.getVariantTintRgb(oreDef.hudColor(), v, oreDef.id());
			}, oreDef.block());
			ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
				OreVariant v = RngOreBlock.readVariantFromStack(stack);
				return RngOreBlock.getVariantTintRgb(oreDef.hudColor(), v, oreDef.id());
			}, oreDef.block().asItem());
		}

		BlockEntityRendererFactories.register(
				ModBlockEntities.RARE_ORE_ENTITY,
				RareOreBlockEntityRenderer::new
		);
	}
}