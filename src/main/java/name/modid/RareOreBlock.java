package name.modid;

import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * Rare ore block (Surreal+ and rare Cave Exclusives) that keeps a crisp 1x1x1 hitbox
 * while attaching a RareOreBlockEntity to render translucent, oversized 3D glowing
 * crystal auras extending smoothly through neighboring blocks (just like REx: Reincarnated).
 */
public class RareOreBlock extends RngOreBlock implements BlockEntityProvider {

    public RareOreBlock(Settings settings) {
        super(settings);
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new RareOreBlockEntity(pos, state);
    }
}
