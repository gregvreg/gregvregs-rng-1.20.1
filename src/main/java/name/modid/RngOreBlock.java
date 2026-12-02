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
 * Base block for all mineable layers, cave base walls, and ores in Gregvregs RNG.
 * Carries an in-world OreVariant property and emits tier-scaled & variant-scaled ambient particles.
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

    @Override
    public BlockState getPlacementState(net.minecraft.item.ItemPlacementContext ctx) {
        net.minecraft.item.ItemStack stack = ctx.getStack();
        OreVariant v = readVariantFromStack(stack);
        return getDefaultState().with(VARIANT, v);
    }

    public static OreVariant readVariantFromStack(net.minecraft.item.ItemStack stack) {
        if (stack != null && stack.hasNbt() && stack.getNbt().contains("RngVariant")) {
            try {
                return OreVariant.valueOf(stack.getNbt().getString("RngVariant"));
            } catch (IllegalArgumentException ignored) {}
        }
        return OreVariant.NORMAL;
    }

    /**
     * Computes a unique, deterministic distinct RGB tint per ore for Ionized & Spectral variants!
     * Normal returns white (0xFFFFFF) for untinted block rendering; Ionized rotates hue +130 deg
     * with electric brightness; Spectral rotates hue -115 deg with cosmic vibrancy.
     */
    public static int getVariantTintRgb(int baseArgb, OreVariant variant, String oreId) {
        if (variant == OreVariant.NORMAL) return 0xFFFFFF;
        int r = (baseArgb >> 16) & 0xFF;
        int g = (baseArgb >> 8) & 0xFF;
        int b = baseArgb & 0xFF;
        float[] hsb = java.awt.Color.RGBtoHSB(r, g, b, null);
        // Add a small per-ore hash jitter so even similarly-colored ores get distinct Ionized/Spectral hues!
        float hashOffset = (Math.abs(oreId.hashCode()) % 100) / 500.0f; // 0.00 .. 0.20
        if (variant == OreVariant.IONIZED) {
            float hue = (hsb[0] + 0.34f + hashOffset) % 1.0f;
            float sat = Math.max(0.72f, Math.min(1.0f, hsb[1] + 0.35f));
            float bri = Math.max(0.90f, hsb[2]);
            return java.awt.Color.HSBtoRGB(hue, sat, bri) & 0xFFFFFF;
        } else {
            float hue = (hsb[0] + 0.67f + hashOffset) % 1.0f;
            float sat = Math.max(0.78f, Math.min(1.0f, hsb[1] + 0.40f));
            float bri = Math.max(0.86f, hsb[2]);
            return java.awt.Color.HSBtoRGB(hue, sat, bri) & 0xFFFFFF;
        }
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
        OreRegistry.OreDefinition def = OreRegistry.getByBlock(this);

        // Variant particles
        if (variant != OreVariant.NORMAL) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 1.25;
            double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 1.25;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 1.25;

            if (variant == OreVariant.IONIZED) {
                world.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0.0, 0.04, 0.0);
            } else if (variant == OreVariant.SPECTRAL) {
                world.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.05, 0.0);
                world.addParticle(ParticleTypes.PORTAL, x, y, z,
                        (random.nextDouble() - 0.5) * 0.3, 0.08, (random.nextDouble() - 0.5) * 0.3);
            }
        }

        if (def == null) return;
        int tierOrd = def.tier().ordinal();
        if (tierOrd < OreTier.SURREAL.ordinal()) return;

        // Tier-scaled ambient particles for rare ores
        double spread = tierOrd >= OreTier.EXOTIC.ordinal() ? 1.55 : 1.15;
        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * spread;
        double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * spread;
        double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * spread;

        if (tierOrd >= OreTier.TRANSCENDENT.ordinal()) {
            world.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.06, 0.0);
            world.addParticle(ParticleTypes.DRAGON_BREATH, x, y, z,
                    (random.nextDouble() - 0.5) * 0.05, 0.04, (random.nextDouble() - 0.5) * 0.05);
            if (random.nextInt(3) == 0) {
                world.addParticle(ParticleTypes.FIREWORK, x, y, z,
                        (random.nextDouble() - 0.5) * 0.08, 0.08, (random.nextDouble() - 0.5) * 0.08);
            }
        } else if (tierOrd >= OreTier.EXOTIC.ordinal()) {
            world.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.04, 0.0);
            if (random.nextInt(2) == 0) {
                world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.0, 0.03, 0.0);
            }
        } else if (tierOrd >= OreTier.MYTHIC.ordinal()) {
            world.addParticle(ParticleTypes.ENCHANT, x, y, z,
                    (random.nextDouble() - 0.5) * 0.4, 0.3, (random.nextDouble() - 0.5) * 0.4);
        } else {
            if (random.nextInt(2) == 0) {
                world.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.02, 0.0);
            }
        }
    }
}
