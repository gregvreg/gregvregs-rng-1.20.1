package name.modid;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/**
 * Base block for all mineable layers and ores in Gregvregs RNG.
 * Carries an in-world OreVariant property so Ionized and Spectral ores persist
 * in the mine and emit distinct glowing particles until mined.
 */
public class RngOreBlock extends Block {

    public static final EnumProperty<OreVariant> VARIANT = EnumProperty.of("variant", OreVariant.class);

    public RngOreBlock(Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(VARIANT, OreVariant.NORMAL));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

    public BlockState withVariant(OreVariant variant) {
        return getDefaultState().with(VARIANT, variant);
    }

    public static OreVariant getVariant(BlockState state) {
        if (state.contains(VARIANT)) {
            return state.get(VARIANT);
        }
        return OreVariant.NORMAL;
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        OreVariant variant = getVariant(state);
        if (variant == OreVariant.NORMAL) return;

        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 1.15;
        double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 1.15;
        double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 1.15;

        if (variant == OreVariant.IONIZED) {
            world.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0.0, 0.03, 0.0);
        } else if (variant == OreVariant.SPECTRAL) {
            world.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.04, 0.0);
            if (random.nextInt(2) == 0) {
                world.addParticle(ParticleTypes.PORTAL, x, y, z,
                        (random.nextDouble() - 0.5) * 0.2, 0.05, (random.nextDouble() - 0.5) * 0.2);
            }
        }
    }
}
