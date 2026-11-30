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
 * Renders REx-style oversized translucent 3D glowing geometry around rare ores
 * while keeping a crisp 1x1x1 hitbox:
 * - Surreal/Mythic/Exotic: clean, sleek translucent aura shell
 * - Exquisite/Transcendent: rotating crystal shell + counter-rotating diamond halo
 * - Enigmatic: double halos + vertical cosmic spire
 * - Unfathomable/Zenith: jaw-dropping 3-shell cosmic core + 2 intersecting orbiting energy rings
 *   + 6 orbiting 3D crystal shards + tall luminous spire passing through adjacent blocks!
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

        // 1. Primary translucent glowing aura shell (simple & sleek for Surreal/Mythic/Exotic)
        float outerScale = (tierOrd >= OreTier.UNFATHOMABLE.ordinal() ? 1.62f
                : (tierOrd >= OreTier.TRANSCENDENT.ordinal() ? 1.46f
                : (tierOrd >= OreTier.EXOTIC.ordinal() ? 1.28f : 1.18f))) * pulse;
        float outerAlpha = tierOrd >= OreTier.UNFATHOMABLE.ordinal() ? 0.36f
                : (tierOrd >= OreTier.EXOTIC.ordinal() ? 0.26f : 0.20f);

        matrices.push();
        matrices.translate(0.5, 0.5, 0.5);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(time * 0.7f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(time * 0.35f));
        drawTranslucentCube(matrices, consumer, outerScale * 0.5f, r, g, b, outerAlpha);
        matrices.pop();

        // 2. Exquisite+ / Spectral: counter-rotating tilted diamond crystal cage
        if (tierOrd >= OreTier.EXQUISITE.ordinal() || variant == OreVariant.SPECTRAL) {
            float haloScale = (tierOrd >= OreTier.UNFATHOMABLE.ordinal() ? 1.85f
                    : (tierOrd >= OreTier.ENIGMATIC.ordinal() ? 1.65f : 1.45f)) * (2.0f - pulse);
            matrices.push();
            matrices.translate(0.5, 0.5, 0.5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(-time * 1.15f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45.0f));
            drawTranslucentCube(matrices, consumer, haloScale * 0.45f,
                    Math.min(1.0f, r + 0.25f), Math.min(1.0f, g + 0.25f), Math.min(1.0f, b + 0.25f), 0.24f);
            matrices.pop();
        }

        // 3. Enigmatic+: glowing vertical cosmic spire extending through adjacent rock
        if (tierOrd >= OreTier.ENIGMATIC.ordinal()) {
            float spireH = tierOrd >= OreTier.UNFATHOMABLE.ordinal() ? 2.65f : 1.85f;
            matrices.push();
            matrices.translate(0.5, 0.5, 0.5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(time * 1.8f));
            drawTranslucentBox(matrices, consumer, 0.20f, spireH, 0.20f, 1.0f, 1.0f, 1.0f, 0.28f);
            matrices.pop();
        }

        // 4. Unfathomable & Zenith: IMPRESSIVE multi-ring orbital spectacle + 6 orbiting 3D shards!
        if (tierOrd >= OreTier.UNFATHOMABLE.ordinal()) {
            // Two intersecting tilted glowing energy rings
            drawOrbitalRing(matrices, consumer, time * 1.3f, 35.0f, 1.15f, 0.08f, r, g, b, 0.42f);
            drawOrbitalRing(matrices, consumer, -time * 1.1f, -55.0f, 1.35f, 0.07f,
                    Math.min(1.0f, r + 0.35f), Math.min(1.0f, g + 0.35f), Math.min(1.0f, b + 0.35f), 0.34f);

            // 6 orbiting 3D glowing crystal shards floating outside the 1x1x1 hitbox
            for (int i = 0; i < 6; i++) {
                float angle = time * 1.6f + (float) (i * Math.PI / 3.0);
                float orbitR = 1.05f + 0.12f * (float) Math.sin(time * 3.0f + i);
                float sx = (float) Math.cos(angle) * orbitR;
                float sz = (float) Math.sin(angle) * orbitR;
                float sy = (float) Math.sin(angle * 2.0f) * 0.45f;

                matrices.push();
                matrices.translate(0.5 + sx, 0.5 + sy, 0.5 + sz);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotation(time * 3.0f + i));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45.0f));
                drawTranslucentBox(matrices, consumer, 0.10f, 0.24f, 0.10f, 1.0f, 1.0f, 1.0f, 0.55f);
                matrices.pop();
            }
        }
    }

    private static void drawOrbitalRing(
            MatrixStack matrices, VertexConsumer vc,
            float spinRad, float tiltDeg, float radius, float thickness,
            float r, float g, float b, float a
    ) {
        int segments = 12;
        float segHalfLen = (float) (Math.PI * radius / segments) * 0.92f;
        matrices.push();
        matrices.translate(0.5, 0.5, 0.5);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(tiltDeg));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(spinRad));
        for (int i = 0; i < segments; i++) {
            float angle = (float) (2.0 * Math.PI * i / segments);
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(angle));
            matrices.translate(radius, 0.0, 0.0);
            drawTranslucentBox(matrices, vc, thickness, thickness, segHalfLen, r, g, b, a);
            matrices.pop();
        }
        matrices.pop();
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

        quad(vc, mat, norm, -hx, -hy, -hz, hx, -hy, -hz, hx, hy, -hz, -hx, hy, -hz, r, g, b, a, 0, 0, -1);
        quad(vc, mat, norm, hx, -hy, hz, -hx, -hy, hz, -hx, hy, hz, hx, hy, hz, r, g, b, a, 0, 0, 1);
        quad(vc, mat, norm, -hx, -hy, hz, -hx, -hy, -hz, -hx, hy, -hz, -hx, hy, hz, r, g, b, a, -1, 0, 0);
        quad(vc, mat, norm, hx, -hy, -hz, hx, -hy, hz, hx, hy, hz, hx, hy, -hz, r, g, b, a, 1, 0, 0);
        quad(vc, mat, norm, -hx, hy, -hz, hx, hy, -hz, hx, hy, hz, -hx, hy, hz, r, g, b, a, 0, 1, 0);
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
