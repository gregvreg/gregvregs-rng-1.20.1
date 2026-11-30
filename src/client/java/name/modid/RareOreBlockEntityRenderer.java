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

        // Surreal & Mythic (standard cube models): keep the sleek translucent aura shell
        if (tierOrd < OreTier.EXOTIC.ordinal()) {
            float outerScale = 1.18f * pulse;
            matrices.push();
            matrices.translate(0.5, 0.5, 0.5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(time * 0.7f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(time * 0.35f));
            drawTranslucentCube(matrices, consumer, outerScale * 0.5f, r, g, b, 0.20f);
            matrices.pop();

            if (variant == OreVariant.SPECTRAL) {
                drawOrbitalRing(matrices, consumer, -time * 1.1f, 35.0f, 0.85f, 0.045f,
                        Math.min(1.0f, r + 0.25f), Math.min(1.0f, g + 0.25f), Math.min(1.0f, b + 0.25f), 0.26f);
            }
            return;
        }

        // Exotic+: custom 3D sculpted models — frame and accentuate them without covering their geometry!
        float hiR = Math.min(1.0f, r + 0.28f);
        float hiG = Math.min(1.0f, g + 0.28f);
        float hiB = Math.min(1.0f, b + 0.28f);

        if (tierOrd == OreTier.EXOTIC.ordinal()) {
            // Exotic: clean, subtle orbiting shimmer ring
            drawOrbitalRing(matrices, consumer, time * 0.9f, 20.0f, 0.76f * pulse, 0.032f, r, g, b, 0.20f);
            if (variant == OreVariant.SPECTRAL) {
                drawOrbitalRing(matrices, consumer, -time * 1.1f, -35.0f, 0.88f, 0.035f, hiR, hiG, hiB, 0.24f);
            }
            return;
        }

        if (tierOrd == OreTier.EXQUISITE.ordinal()) {
            // Exquisite: refined tilted halo ring framing the 3D crystal
            drawOrbitalRing(matrices, consumer, time * 1.0f, 30.0f, 0.92f * pulse, 0.04f, r, g, b, 0.26f);
            drawOrbitalRing(matrices, consumer, -time * 0.8f, -30.0f, 0.92f * (2.0f - pulse), 0.03f, hiR, hiG, hiB, 0.18f);
            return;
        }

        if (tierOrd == OreTier.TRANSCENDENT.ordinal()) {
            // Transcendent: dual intersecting energy rings + 3 orbiting crystal motes
            drawOrbitalRing(matrices, consumer, time * 1.1f, 32.0f, 1.08f * pulse, 0.045f, r, g, b, 0.28f);
            drawOrbitalRing(matrices, consumer, -time * 0.9f, -40.0f, 1.18f, 0.038f, hiR, hiG, hiB, 0.22f);
            drawOrbitingShards(matrices, consumer, time, 3, 1.05f, 0.32f, 0.06f, 0.15f, hiR, hiG, hiB, 0.44f);
            return;
        }

        if (tierOrd == OreTier.ENIGMATIC.ordinal()) {
            // Enigmatic: wide dual orbital rings + slender vertical spire beam + 4 orbiting shards
            drawOrbitalRing(matrices, consumer, time * 1.2f, 35.0f, 1.25f * pulse, 0.055f, r, g, b, 0.32f);
            drawOrbitalRing(matrices, consumer, -time * 1.0f, -48.0f, 1.38f, 0.045f, hiR, hiG, hiB, 0.25f);
            matrices.push();
            matrices.translate(0.5, 0.5, 0.5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(time * 1.6f));
            drawTranslucentBox(matrices, consumer, 0.12f, 2.05f, 0.12f, 1.0f, 1.0f, 1.0f, 0.22f);
            matrices.pop();
            drawOrbitingShards(matrices, consumer, time, 4, 1.22f, 0.40f, 0.075f, 0.18f, 1.0f, 1.0f, 1.0f, 0.48f);
            return;
        }

        // Unfathomable & Zenith: grand cosmic orbital spectacle framing the massive 3D sculpture!
        drawOrbitalRing(matrices, consumer, time * 1.3f, 32.0f, 1.50f * pulse, 0.065f, r, g, b, 0.36f);
        drawOrbitalRing(matrices, consumer, -time * 1.1f, -52.0f, 1.72f, 0.055f, hiR, hiG, hiB, 0.28f);
        matrices.push();
        matrices.translate(0.5, 0.5, 0.5);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(time * 1.8f));
        drawTranslucentBox(matrices, consumer, 0.14f, 2.95f, 0.14f, 1.0f, 1.0f, 1.0f, 0.24f);
        matrices.pop();
        drawOrbitingShards(matrices, consumer, time, 6, 1.48f, 0.55f, 0.09f, 0.22f, 1.0f, 1.0f, 1.0f, 0.54f);
    }

    private static void drawOrbitingShards(
            MatrixStack matrices, VertexConsumer vc, float time,
            int count, float baseRadius, float verticalAmp,
            float halfW, float halfH, float r, float g, float b, float a
    ) {
        for (int i = 0; i < count; i++) {
            float angle = time * 1.5f + (float) (i * (2.0 * Math.PI / count));
            float orbitR = baseRadius + 0.10f * (float) Math.sin(time * 2.8f + i);
            float sx = (float) Math.cos(angle) * orbitR;
            float sz = (float) Math.sin(angle) * orbitR;
            float sy = (float) Math.sin(angle * 2.0f) * verticalAmp;

            matrices.push();
            matrices.translate(0.5 + sx, 0.5 + sy, 0.5 + sz);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(time * 2.8f + i));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45.0f));
            drawTranslucentBox(matrices, vc, halfW, halfH, halfW, r, g, b, a);
            matrices.pop();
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
