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

        int baseRgb = def != null ? (def.hudColor() & 0xFFFFFF) : 0xFFFFFF;
        int effRgb = (variant == OreVariant.NORMAL)
                ? baseRgb
                : getVariantTintRgb(0xFF000000 | baseRgb, variant, def != null ? def.id() : "ore");
        org.joml.Vector3f primaryCol = rgbToVec3(effRgb);
        org.joml.Vector3f brightCol = new org.joml.Vector3f(
                Math.min(1.0f, primaryCol.x + 0.35f),
                Math.min(1.0f, primaryCol.y + 0.35f),
                Math.min(1.0f, primaryCol.z + 0.35f)
        );

        // Rich per-ore colored variant particles!
        if (variant != OreVariant.NORMAL) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 1.35;
            double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 1.35;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 1.35;

            world.addParticle(new net.minecraft.particle.DustColorTransitionParticleEffect(primaryCol, brightCol, 1.15f),
                    x, y, z, 0.0, 0.04, 0.0);
            if (variant == OreVariant.IONIZED) {
                world.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0.0, 0.05, 0.0);
            } else if (variant == OreVariant.SPECTRAL) {
                world.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.06, 0.0);
                world.addParticle(ParticleTypes.PORTAL, x, y, z,
                        (random.nextDouble() - 0.5) * 0.3, 0.09, (random.nextDouble() - 0.5) * 0.3);
            }
        }

        if (def == null) return;
        int tierOrd = def.tier().ordinal();
        if (tierOrd < OreTier.SURREAL.ordinal()) return;

        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;

        // Tier-scaled RGB colored particle vortices & luminous wisps (looks insane with Iris Shaders!)
        if (tierOrd >= OreTier.UNFATHOMABLE.ordinal()) {
            // Colossal rising RGB spiral vortex + twinkling starfield!
            double radius = tierOrd >= OreTier.IMAGINARY.ordinal() ? 4.2
                    : (tierOrd >= OreTier.ZENITH.ordinal() ? 3.6
                    : (tierOrd >= OreTier.OTHERWORLDLY.ordinal() ? 3.1 : 2.4));
            int count = tierOrd >= OreTier.OTHERWORLDLY.ordinal() ? 5 : 3;
            for (int i = 0; i < count; i++) {
                double ang = random.nextDouble() * Math.PI * 2.0;
                double r = 0.6 + random.nextDouble() * radius;
                double px = cx + Math.cos(ang) * r;
                double py = cy + (random.nextDouble() - 0.35) * radius * 1.4;
                double pz = cz + Math.sin(ang) * r;
                world.addParticle(new net.minecraft.particle.DustColorTransitionParticleEffect(primaryCol, brightCol, 1.65f),
                        px, py, pz, -Math.sin(ang) * 0.08, 0.07, Math.cos(ang) * 0.08);
            }
            double sx = cx + (random.nextDouble() - 0.5) * radius * 1.5;
            double sy = cy + (random.nextDouble() - 0.4) * radius * 1.5;
            double sz = cz + (random.nextDouble() - 0.5) * radius * 1.5;
            world.addParticle(ParticleTypes.END_ROD, sx, sy, sz, 0.0, 0.06, 0.0);
            if (random.nextInt(3) == 0) {
                world.addParticle(ParticleTypes.FIREWORK, sx, sy, sz,
                        (random.nextDouble() - 0.5) * 0.08, 0.10, (random.nextDouble() - 0.5) * 0.08);
            }
        } else if (tierOrd >= OreTier.TRANSCENDENT.ordinal()) {
            double ang = random.nextDouble() * Math.PI * 2.0;
            double r = 0.9 + random.nextDouble() * 1.1;
            world.addParticle(new net.minecraft.particle.DustColorTransitionParticleEffect(primaryCol, brightCol, 1.35f),
                    cx + Math.cos(ang) * r, cy + (random.nextDouble() - 0.3) * 1.8, cz + Math.sin(ang) * r,
                    0.0, 0.06, 0.0);
            world.addParticle(ParticleTypes.END_ROD,
                    cx + (random.nextDouble() - 0.5) * 1.6, cy + (random.nextDouble() - 0.5) * 1.6, cz + (random.nextDouble() - 0.5) * 1.6,
                    0.0, 0.05, 0.0);
        } else if (tierOrd >= OreTier.EXOTIC.ordinal()) {
            double x = cx + (random.nextDouble() - 0.5) * 1.5;
            double y = cy + (random.nextDouble() - 0.5) * 1.5;
            double z = cz + (random.nextDouble() - 0.5) * 1.5;
            world.addParticle(new net.minecraft.particle.DustColorTransitionParticleEffect(primaryCol, brightCol, 1.15f),
                    x, y, z, 0.0, 0.04, 0.0);
            if (random.nextInt(2) == 0) {
                world.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.04, 0.0);
            }
        } else {
            double x = cx + (random.nextDouble() - 0.5) * 1.2;
            double y = cy + (random.nextDouble() - 0.5) * 1.2;
            double z = cz + (random.nextDouble() - 0.5) * 1.2;
            world.addParticle(new net.minecraft.particle.DustParticleEffect(primaryCol, 0.95f),
                    x, y, z, 0.0, 0.03, 0.0);
        }
    }

    public static org.joml.Vector3f rgbToVec3(int rgb) {
        return new org.joml.Vector3f(
                ((rgb >> 16) & 0xFF) / 255.0f,
                ((rgb >> 8) & 0xFF) / 255.0f,
                (rgb & 0xFF) / 255.0f
        );
    }
}
