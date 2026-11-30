package name.modid;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.List;

public class ModBlockEntities {

    public static BlockEntityType<RareOreBlockEntity> RARE_ORE_ENTITY;

    public static void register() {
        List<Block> rareBlocks = ModBlocks.getRare3DBlocks();
        RARE_ORE_ENTITY = Registry.register(
                Registries.BLOCK_ENTITY_TYPE,
                new Identifier(GregvregsRng.MOD_ID, "rare_ore_entity"),
                FabricBlockEntityTypeBuilder.create(
                        RareOreBlockEntity::new,
                        rareBlocks.toArray(new Block[0])
                ).build()
        );
    }
}
