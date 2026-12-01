package name.modid;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GregvregsRng implements ModInitializer {
	public static final String MOD_ID = "gregvregs_rng";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModBlocks.registerBlocks();
		ModBlockEntities.register();
		ModSounds.init();
		OreRegistry.registerOres();
		ModItems.registerItems();
		ModPickaxes.registerPickaxes();
		ModItems.registerItemGroup();
		ModNetworking.registerServerEvents();
		RngMiningListener.register();
		LunaSpawnGenerator.register();
		NaturaSpawnGenerator.register();
		ServerEventManager.register();
		LunaPlayerQoL.register();
		ModCommands.register();
		LOGGER.info("Gregvregs RNG mod loaded!");
	}
}