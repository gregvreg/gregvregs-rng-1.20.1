package name.modid;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Renders REx-style oversized, translucent, glowing 3D crystal shells and halos
 * around rare ores while preserving a crisp 1x1x1 block hitbox.
 * Visual intensity scales with OreTier (Surreal -> Zenith) and Ionized/Spectral variants.
 */
public class RareOreBlockEntityRenderer implements BlockEntityRenderer<RareOreBlockEntity> {

    private static final Identifier BEAM_TEX = new Identifier("minecraft", "textures/entity/beacon_beam.png");

    public RareOreBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
    }

    @Override
    public boolean rendersOutsideBoundingBox(RareOreBlockEntity blockEntity) {
        return true;
    }

    @Override
    public void render(
            RareOreBlockEntity entity,
            float tickDelta,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            int overlay
    ) {
        if (entity.getWorld() == null) return;
        BlockState state = entity.getCachedState();
        OreRegistry.OreDefinition def = OreRegistry.getByBlock(state.getBlock());
        if (def == null) return;

        OreVariant variant = RngOreBlock.getVariant(state);
        int tierOrd = def.tier().ordinal();

        float time = (entity.getWorld().getTime() + tickDelta) * 0.05f;
        float pulse = 1.0f + (float) Math.sin(time * 2.2f) * 0.06f;

        int baseColor = variant == OreVariant.SPECTRAL
                ? 0xFFFF55FF
                : (variant == OreVariant.IONIZED ? 0xFF55FFFF : def.hudColor());

        float r = ((baseColor >> 16) & 0xFF) / 255.0f;
        float g = ((baseColor >> 8) & 0xFF) / 255.0f;
        float b = (baseColor & 0xFF) / 255.0f;

        VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getBeaconBeam(BEAM_TEX, true));

        // 1. Primary oversized translucent glowing outer cube (passes through adjacent blocks!)
        float outerScale = (tierOrd >= OreTier.TRANSCENDENT.ordinal() ? 1.52f
                : (tierOrd >= OreTier.EXOTIC.ordinal() ? 1.38f : 1.24f)) * pulse;
        float outerAlpha = tierOrd >= OreTier.EXOTIC.ordinal() ? 0.34f : 0.24f;

        matrices.push();
        matrices.translate(0.5, 0.5, 0.5);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(time * 0.7f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(time * 0.35f));
        drawTranslucentCube(matrices, consumer, outerScale * 0.5f, r, g, b, outerAlpha);
        matrices.pop();

        // 2. Exotic+ / Spectral: counter-rotating tilted inner-outer diamond halo
        if (tierOrd >= OreTier.EXOTIC.ordinal() || variant == OreVariant.SPECTRAL) {
            float haloScale = (tierOrd >= OreTier.ENIGMATIC.ordinal() ? 1.72f : 1.50f) * (2.0f - pulse);
            matrices.push();
            matrices.translate(0.5, 0.5, 0.5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(-time * 1.15f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45.0f));
            drawTranslucentCube(matrices, consumer, haloScale * 0.45f,
                    Math.min(1.0f, r + 0.25f), Math.min(1.0f, g + 0.25f), Math.min(1.0f, b + 0.25f), 0.22f);
            matrices.pop();
        }

        // 3. Transcendent+: glowing vertical cosmic spire extending above & below the block
        if (tierOrd >= OreTier.TRANSCENDENT.ordinal()) {
            matrices.push();
            matrices.translate(0.5, 0.5, 0.5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(time * 1.8f));
            drawTranslucentBox(matrices, consumer, 0.22f, 1.85f, 0.22f, 1.0f, 1.0f, 1.0f, 0.26f);
            matrices.pop();
        }
    }

    private static void drawTranslucentCube(
            MatrixStack matrices, VertexConsumer vc, float h,
            float r, float g, float b, float a
    ) {
        drawTranslucentBox(matrices, vc, h, h, h, r, g, b, a);
    }

    private static void drawTranslucentBox(
            MatrixStack matrices, VertexConsumer vc,
            float hx, float hy, float hz,
            float r, float g, float b, float a
    ) {
        Matrix4f mat = matrices.peek().getPositionMatrix();
        Matrix3f norm = matrices.peek().getNormalMatrix();

        // North (-Z)
        quad(vc, mat, norm, -hx, -hy, -hz, hx, -hy, -hz, hx, hy, -hz, -hx, hy, -hz, r, g, b, a, 0, 0, -1);
        // South (+Z)
        quad(vc, mat, norm, hx, -hy, hz, -hx, -hy, hz, -hx, hy, hz, hx, hy, hz, r, g, b, a, 0, 0, 1);
        // West (-X)
        quad(vc, mat, norm, -hx, -hy, hz, -hx, -hy, -hz, -hx, hy, -hz, -hx, hy, hz, r, g, b, a, -1, 0, 0);
        // East (+X)
        quad(vc, mat, norm, hx, -hy, -hz, hx, -hy, hz, hx, hy, hz, hx, hy, -hz, r, g, b, a, 1, 0, 0);
        // Top (+Y)
        quad(vc, mat, norm, -hx, hy, -hz, hx, hy, -hz, hx, hy, hz, -hx, hy, hz, r, g, b, a, 0, 1, 0);
        // Bottom (-Y)
        quad(vc, mat, norm, -hx, -hy, hz, hx, -hy, hz, hx, -hy, -hz, -hx, -hy, -hz, r, g, b, a, 0, -1, 0);
    }

    private static void quad(
            VertexConsumer vc, Matrix4f mat, Matrix3f norm,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float x4, float y4, float z4,
            float r, float g, float b, float a,
            float nx, float ny, float nz
    ) {
        int fullLight = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        int overlay = OverlayTexture.DEFAULT_UV;
        vc.vertex(mat, x1, y1, z1).color(r, g, b, a).texture(0f, 0f).overlay(overlay).light(fullLight).normal(norm, nx, ny, nz).next();
        vc.vertex(mat, x2, y2, z2).color(r, g, b, a).texture(1f, 0f).overlay(overlay).light(fullLight).normal(norm, nx, ny, nz).next();
        vc.vertex(mat, x3, y3, z3).color(r, g, b, a).texture(1f, 1f).overlay(overlay).light(fullLight).normal(norm, nx, ny, nz).next();
        vc.vertex(mat, x4, y4, z4).color(r, g, b, a).texture(0f, 1f).overlay(overlay).light(fullLight).normal(norm, nx, ny, nz).next();
    }
}
