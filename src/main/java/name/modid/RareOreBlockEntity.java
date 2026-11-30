package name.modid;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/**
 * Lightweight BlockEntity attached to RareOreBlock instances to drive
 * oversized translucent 3D aura/crystal rendering via RareOreBlockEntityRenderer.
 */
public class RareOreBlockEntity extends BlockEntity {

    public RareOreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RARE_ORE_ENTITY, pos, state);
    }
}
