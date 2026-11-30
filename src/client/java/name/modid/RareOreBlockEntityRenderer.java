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
 * Renders REx-style oversized 3D glowing spectacles around rare ores while keeping
 * a crisp 1x1x1 hitbox:
 * - Surreal/Mythic/Exotic/Exquisite/Transcendent/Enigmatic: tier-scaled framing effects
 * - Unfathomable / Otherworldly / Zenith: bespoke, massive 6x6x6 to 8x8x8 animated 3D
 *   centerpiece spectacles — each ore has its own unique architecture & motion!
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
    public int getRenderDistance() {
        return 128;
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

        // === Surreal & Mythic (untouched) ===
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

        float hiR = Math.min(1.0f, r + 0.28f);
        float hiG = Math.min(1.0f, g + 0.28f);
        float hiB = Math.min(1.0f, b + 0.28f);

        // === Exotic through Enigmatic (untouched) ===
        if (tierOrd == OreTier.EXOTIC.ordinal()) {
            drawOrbitalRing(matrices, consumer, time * 0.9f, 20.0f, 0.76f * pulse, 0.032f, r, g, b, 0.20f);
            if (variant == OreVariant.SPECTRAL) {
                drawOrbitalRing(matrices, consumer, -time * 1.1f, -35.0f, 0.88f, 0.035f, hiR, hiG, hiB, 0.24f);
            }
            return;
        }

        if (tierOrd == OreTier.EXQUISITE.ordinal()) {
            drawOrbitalRing(matrices, consumer, time * 1.0f, 30.0f, 0.92f * pulse, 0.04f, r, g, b, 0.26f);
            drawOrbitalRing(matrices, consumer, -time * 0.8f, -30.0f, 0.92f * (2.0f - pulse), 0.03f, hiR, hiG, hiB, 0.18f);
            return;
        }

        if (tierOrd == OreTier.TRANSCENDENT.ordinal()) {
            drawOrbitalRing(matrices, consumer, time * 1.1f, 32.0f, 1.08f * pulse, 0.045f, r, g, b, 0.28f);
            drawOrbitalRing(matrices, consumer, -time * 0.9f, -40.0f, 1.18f, 0.038f, hiR, hiG, hiB, 0.22f);
            drawOrbitingShards(matrices, consumer, time, 3, 1.05f, 0.32f, 0.06f, 0.15f, hiR, hiG, hiB, 0.44f);
            return;
        }

        if (tierOrd == OreTier.ENIGMATIC.ordinal()) {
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

        // === Unfathomable / Otherworldly / Zenith: UNIQUE 6x6x6 - 8x8x8 SPECTACLES! ===
        switch (def.id()) {
            case "celestial_pulsar" -> renderCelestialPulsar(matrices, consumer, time, pulse);
            case "emerald_arcana" -> renderEmeraldArcana(matrices, consumer, time, pulse);
            case "astral_galaxy" -> renderAstralGalaxy(matrices, consumer, time, pulse);
            case "chaotic_anomaly" -> renderChaoticAnomaly(matrices, consumer, time, pulse);
            case "moonfall_relic" -> renderMoonfallRelic(matrices, consumer, time, pulse);
            case "tectonic_aegis" -> renderTectonicAegis(matrices, consumer, time, pulse);
            case "helios_collapse" -> renderHeliosCollapse(matrices, consumer, time, pulse);
            case "event_horizon" -> renderEventHorizon(matrices, consumer, time, pulse);
            case "cryo_monarch" -> renderCryoMonarch(matrices, consumer, time, pulse);
            case "chromatic_nexus" -> renderChromaticNexus(matrices, consumer, time, pulse);
            case "sovereign_aurora" -> renderSovereignAurora(matrices, consumer, time, pulse);
            case "zenith_core" -> renderZenithCore(matrices, consumer, time, pulse);
            default -> renderZenithCore(matrices, consumer, time, pulse);
        }
    }

    // 1. CELESTIAL PULSAR (Otherworldly - Electric Blue 8-block Pulsar with giant equatorial ring & polar flares)
    private static void renderCelestialPulsar(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        // Giant 7.2-block-wide ultra-sleek equatorial energy ring + double rim
        drawOrbitalRingSeg(m, vc, t * 1.1f, 6.0f, 3.6f, 0.06f, 0.04f, 24, 0.15f, 0.72f, 1.0f, 0.55f);
        drawOrbitalRingSeg(m, vc, -t * 1.4f, 6.0f, 3.35f, 0.04f, 0.03f, 24, 0.65f, 0.92f, 1.0f, 0.45f);
        // Inner magnetic field ripples
        drawOrbitalRingSeg(m, vc, t * 0.8f, 90.0f, 1.45f, 0.03f, 0.03f, 16, 0.10f, 0.55f, 1.0f, 0.22f);
        drawOrbitalRingSeg(m, vc, -t * 0.8f, 90.0f, 1.95f, 0.025f, 0.025f, 16, 0.10f, 0.55f, 1.0f, 0.16f);

        // Twin 8-block-tall vertical polar plasma jets
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(4.0f));
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 2.5f));
        drawTranslucentBox(m, vc, 0.12f * pulse, 4.1f, 0.12f * pulse, 0.85f, 0.97f, 1.0f, 0.65f);
        drawTranslucentBox(m, vc, 0.28f * pulse, 3.9f, 0.28f * pulse, 0.08f, 0.62f, 1.0f, 0.30f);

        // Polar plasma flare clouds at top (+3.7) and bottom (-3.7)
        for (int dir = -1; dir <= 1; dir += 2) {
            float py = dir * 3.65f;
            m.push();
            m.translate(0.0, py, 0.0);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 1.8f * dir));
            drawTranslucentBox(m, vc, 0.85f * pulse, 0.55f, 0.85f * pulse, 0.12f, 0.78f, 1.0f, 0.38f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0f));
            drawTranslucentBox(m, vc, 1.25f * (2.0f - pulse), 0.38f, 1.25f * (2.0f - pulse), 0.05f, 0.45f, 1.0f, 0.24f);
            m.pop();
        }
        m.pop();
    }

    // 2. EMERALD ARCANA (Otherworldly - 6.6-block Concentric Counter-Rotating Runic Seal)
    private static void renderEmeraldArcana(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        // 3 giant concentric emerald runic rings tilted at 22 deg
        drawOrbitalRingSeg(m, vc, t * 0.9f, 22.0f, 1.8f * pulse, 0.06f, 0.05f, 18, 0.65f, 1.0f, 0.78f, 0.52f);
        drawOrbitalRingSeg(m, vc, -t * 0.65f, 22.0f, 2.65f, 0.07f, 0.05f, 24, 0.15f, 0.98f, 0.42f, 0.48f);
        drawOrbitalRingSeg(m, vc, t * 0.45f, 22.0f, 3.35f, 0.09f, 0.06f, 24, 0.08f, 0.85f, 0.32f, 0.42f);

        // Inner rotating hexagonal rune lattice (6 glowing diagonal struts)
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(22.0f));
        m.multiply(RotationAxis.POSITIVE_Y.rotation(-t * 1.2f));
        for (int i = 0; i < 6; i++) {
            float a = (float) (i * Math.PI / 3.0);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(1.35, 0.0, 0.0);
            drawTranslucentBox(m, vc, 0.05f, 0.05f, 0.78f, 0.72f, 1.0f, 0.80f, 0.55f);
            m.pop();
        }
        // 12 floating outer runic stone/crystal tablets drifting around r = 3.7
        for (int i = 0; i < 12; i++) {
            float a = t * 0.35f + (float) (i * Math.PI / 6.0);
            float rad = 3.75f + 0.18f * (float) Math.sin(t * 2.0f + i);
            float yOff = 0.25f * (float) Math.cos(t * 1.8f + i * 1.3f);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(rad, yOff, 0.0);
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(25.0f));
            drawTranslucentBox(m, vc, 0.12f, 0.42f, 0.26f, 0.12f, 0.88f, 0.38f, 0.36f);
            m.pop();
        }
        m.pop();
    }

    // 3. ASTRAL GALAXY (Otherworldly - 7.5-block Sweeping Spiral Galaxy with 48 Stars)
    private static void renderAstralGalaxy(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(18.0f));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(12.0f));

        // Blinding white-cyan galactic core
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 1.4f));
        drawTranslucentBox(m, vc, 0.65f * pulse, 0.35f * pulse, 0.65f * pulse, 0.90f, 1.0f, 1.0f, 0.65f);
        m.pop();

        // 4 sweeping logarithmic spiral arms (12 star-clusters per arm = 48 glowing nodes!)
        for (int arm = 0; arm < 4; arm++) {
            float armOffset = (float) (arm * Math.PI * 0.5);
            for (int step = 1; step <= 12; step++) {
                float frac = step / 12.0f;
                float radius = 0.55f + frac * 3.35f; // up to 3.9 blocks radius = 7.8 blocks wide!
                float angle = t * 0.75f + armOffset + frac * 2.85f;
                float sx = (float) Math.cos(angle) * radius;
                float sz = (float) Math.sin(angle) * radius;
                float sy = (float) Math.sin(frac * Math.PI * 2.0f + t) * 0.18f;

                // Color gradient: white-cyan core -> aqua -> deep cosmic violet/magenta
                float cr = 0.25f + frac * 0.65f;
                float cg = 1.0f - frac * 0.78f;
                float cb = 1.0f;
                float size = (0.24f - frac * 0.11f) * (1.0f + 0.15f * (float) Math.sin(t * 3.0f + step));

                m.push();
                m.translate(sx, sy, sz);
                m.multiply(RotationAxis.POSITIVE_Y.rotation(angle));
                drawTranslucentBox(m, vc, size * 1.5f, size * 0.45f, size * 0.85f, cr, cg, cb, 0.52f - frac * 0.16f);
                m.pop();
            }
        }
        m.pop();

        // Wide outer purple nebula halo rings
        drawOrbitalRingSeg(m, vc, -t * 0.35f, 18.0f, 3.65f, 0.14f, 0.04f, 24, 0.58f, 0.18f, 0.95f, 0.26f);
        drawOrbitalRingSeg(m, vc, t * 0.5f, 18.0f, 2.35f, 0.09f, 0.03f, 20, 0.18f, 0.92f, 1.0f, 0.32f);
    }

    // 4. CHAOTIC ANOMALY (Otherworldly - 7-block Neon Purple & Toxic Green Chaos Portal)
    private static void renderChaoticAnomaly(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        // Inner violent toxic-green corona around pitch-black core
        m.push();
        m.translate(0.5, 0.5, 0.5);
        drawTranslucentCube(m, vc, 0.55f, 0.04f, 0.01f, 0.08f, 0.92f);
        for (int i = 0; i < 8; i++) {
            float a = -t * 1.6f + (float) (i * Math.PI / 4.0);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(20.0f * (float) Math.sin(t * 2.0f + i)));
            m.translate(0.95f * pulse, 0.0, 0.0);
            drawTranslucentBox(m, vc, 0.48f, 0.14f, 0.14f, 0.48f, 1.0f, 0.18f, 0.58f);
            m.pop();
        }

        // 6 giant curving neon-magenta energy tendrils bursting outward to radius 3.6 with green tips
        for (int i = 0; i < 6; i++) {
            float baseA = t * 0.65f + (float) (i * Math.PI / 3.0);
            for (int seg = 1; seg <= 5; seg++) {
                float f = seg / 5.0f;
                float rad = 0.8f + f * 2.85f;
                float bend = baseA + f * 0.95f + 0.18f * (float) Math.sin(t * 2.5f + i);
                float sx = (float) Math.cos(bend) * rad;
                float sz = (float) Math.sin(bend) * rad;
                float sy = (float) Math.sin(f * Math.PI + i) * 0.75f;
                m.push();
                m.translate(sx, sy, sz);
                m.multiply(RotationAxis.POSITIVE_Y.rotation(-bend));
                if (seg == 5) {
                    // Glowing arrowhead tip
                    drawTranslucentBox(m, vc, 0.36f, 0.12f, 0.24f, 0.98f, 0.15f, 1.0f, 0.68f);
                } else {
                    float cr = seg == 4 ? 0.55f : 0.88f;
                    float cg = seg == 4 ? 1.0f : 0.12f;
                    float cb = seg == 4 ? 0.20f : 1.0f;
                    drawTranslucentBox(m, vc, 0.32f, 0.09f, 0.11f, cr, cg, cb, 0.52f);
                }
                m.pop();
            }
        }

        // Signature offset floating neon nested-square glitch frame (like Reference Image 1!)
        float gx = -1.75f + 0.15f * (float) Math.sin(t * 3.1f);
        float gy = 0.65f + 0.22f * (float) Math.cos(t * 2.4f);
        float gz = 0.85f;
        m.push();
        m.translate(gx, gy, gz);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.5f));
        drawSquareFrame(m, vc, 0.58f, 0.05f, 0.85f, 0.25f, 1.0f, 0.65f);
        drawSquareFrame(m, vc, 0.36f, 0.045f, 0.65f, 1.0f, 0.30f, 0.72f);
        drawTranslucentBox(m, vc, 0.16f, 0.16f, 0.16f, 0.85f, 1.0f, 0.55f, 0.65f);
        m.pop();
        m.pop();
    }

    // 5. MOONFALL RELIC (Unfathomable - 6.5-block Shattered Twin Crescent Moons + Spiraling Meteorites)
    private static void renderMoonfallRelic(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        // Twin giant opposing crescent arcs (radius 2.9)
        for (int arc = 0; arc < 2; arc++) {
            float arcBase = t * 0.6f + (float) (arc * Math.PI);
            for (int k = -4; k <= 4; k++) {
                float a = arcBase + k * 0.22f;
                float taper = 1.0f - Math.abs(k) * 0.17f;
                float rad = 2.85f * pulse;
                m.push();
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(28.0f));
                m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
                m.translate(rad, 0.0, 0.0);
                drawTranslucentBox(m, vc, 0.20f * taper, 0.42f * taper, 0.38f, 0.75f, 0.92f, 1.0f, 0.52f);
                m.pop();
            }
        }
        // 10 drifting lunar meteorite fragments rising in a slow spiral
        for (int i = 0; i < 10; i++) {
            float a = -t * 0.85f + (float) (i * Math.PI * 0.2);
            float rad = 1.65f + (i % 3) * 0.75f;
            float y = -2.2f + ((t * 0.6f + i * 0.45f) % 4.4f);
            m.push();
            m.translate((float) Math.cos(a) * rad, y, (float) Math.sin(a) * rad);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 2.0f + i));
            m.multiply(RotationAxis.POSITIVE_X.rotation(t * 1.5f + i));
            drawTranslucentBox(m, vc, 0.16f, 0.24f, 0.16f, 0.65f, 0.86f, 1.0f, 0.48f);
            m.pop();
        }
        m.pop();
    }

    // 6. TECTONIC AEGIS (Unfathomable - 6x6x6 Breathing Floating Shield-Monolith Fortress)
    private static void renderTectonicAegis(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        float breathe = 2.55f + 0.35f * (float) Math.sin(t * 1.6f);
        // 4 massive floating armored tectonic shield walls
        for (int i = 0; i < 4; i++) {
            float a = t * 0.4f + (float) (i * Math.PI * 0.5);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(breathe, 0.15f * (float) Math.sin(t * 2.0f + i), 0.0);
            // Outer dark-cobalt shield plate
            drawTranslucentBox(m, vc, 0.18f, 1.55f, 0.88f, 0.18f, 0.45f, 0.92f, 0.45f);
            // Inner glowing azure energy vein
            drawTranslucentBox(m, vc, 0.22f, 1.25f, 0.16f, 0.55f, 0.92f, 1.0f, 0.62f);
            // Horizontal energy tether back to core
            m.translate(-breathe * 0.5f, 0.0, 0.0);
            drawTranslucentBox(m, vc, breathe * 0.45f, 0.06f, 0.06f, 0.35f, 0.82f, 1.0f, 0.45f);
            m.pop();
        }
        // Floating hexagonal aegis keystone above (+2.6) and below (-2.6)
        m.push();
        m.translate(0.0, 2.55f, 0.0);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(-t * 1.1f));
        drawTranslucentBox(m, vc, 0.65f, 0.22f, 0.65f, 0.45f, 0.88f, 1.0f, 0.45f);
        m.pop();
        m.push();
        m.translate(0.0, -2.55f, 0.0);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 1.1f));
        drawTranslucentBox(m, vc, 0.65f, 0.22f, 0.65f, 0.45f, 0.88f, 1.0f, 0.45f);
        m.pop();
        m.pop();
    }

    // 7. HELIOS COLLAPSE (Unfathomable - 7x7x7 Collapsing Star with 4 Giant Arched Solar Prominence Loops)
    private static void renderHeliosCollapse(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        // Pulsing multi-shell solar furnace
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 1.2f));
        drawTranslucentCube(m, vc, 1.05f * pulse, 1.0f, 0.62f, 0.12f, 0.32f);
        m.pop();

        // 4 gigantic arched solar prominence plasma loops leaping 3.3 blocks out!
        for (int loop = 0; loop < 4; loop++) {
            float loopYaw = t * 0.5f + (float) (loop * Math.PI * 0.5);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(loopYaw));
            for (int k = 0; k <= 8; k++) {
                float theta = (float) (k * Math.PI / 8.0);
                float rx = 1.15f + (float) Math.sin(theta) * 2.25f;
                float ry = (float) Math.cos(theta) * 1.85f;
                m.push();
                m.translate(rx, ry, 0.0);
                m.multiply(RotationAxis.POSITIVE_Z.rotation(-theta));
                drawTranslucentBox(m, vc, 0.16f, 0.32f, 0.16f, 1.0f, 0.42f + 0.45f * (float) Math.sin(theta), 0.08f, 0.55f);
                m.pop();
            }
            m.pop();
        }

        // 8 radial flare lances bursting outward
        for (int i = 0; i < 8; i++) {
            float a = -t * 0.9f + (float) (i * Math.PI * 0.25);
            float reach = 2.6f + 0.45f * (float) Math.sin(t * 3.0f + i);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((i % 2 == 0 ? 30.0f : -30.0f)));
            m.translate(reach * 0.5f, 0.0, 0.0);
            drawTranslucentBox(m, vc, reach * 0.5f, 0.07f, 0.07f, 1.0f, 0.85f, 0.30f, 0.50f);
            m.pop();
        }
        m.pop();
    }

    // 8. EVENT HORIZON (Unfathomable - 8x6x8 Gargantua Black Hole + Massive Accretion Disk + Lensing Halo)
    private static void renderEventHorizon(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        // Pitch-black singularity void core
        m.push();
        m.translate(0.5, 0.5, 0.5);
        drawTranslucentCube(m, vc, 0.82f, 0.02f, 0.01f, 0.04f, 0.96f);
        m.pop();

        // Massive 8-block-wide multi-layered crimson-magenta accretion disk (tilted 16 deg)
        drawOrbitalRingSeg(m, vc, t * 2.0f, 16.0f, 1.65f, 0.22f, 0.04f, 24, 1.0f, 0.82f, 0.92f, 0.65f);
        drawOrbitalRingSeg(m, vc, t * 1.4f, 16.0f, 2.55f, 0.34f, 0.04f, 24, 1.0f, 0.18f, 0.48f, 0.52f);
        drawOrbitalRingSeg(m, vc, t * 0.9f, 16.0f, 3.65f, 0.42f, 0.03f, 28, 0.72f, 0.08f, 0.35f, 0.36f);

        // Vertical gravitational lensing halo arching over & under the black hole
        drawOrbitalRingSeg(m, vc, -t * 1.1f, 90.0f, 2.25f, 0.10f, 0.05f, 24, 1.0f, 0.35f, 0.68f, 0.42f);
        drawOrbitalRingSeg(m, vc, t * 0.8f, 90.0f, 2.75f, 0.07f, 0.04f, 24, 0.85f, 0.12f, 0.45f, 0.25f);
    }

    // 9. CRYO MONARCH (Unfathomable - Frozen Cave: 6x7x6 Glacial Cathedral Crown)
    private static void renderCryoMonarch(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        // 8 towering floating ice-cathedral spires arranged in a royal crown
        for (int i = 0; i < 8; i++) {
            float a = t * 0.45f + (float) (i * Math.PI * 0.25);
            float rad = 2.45f;
            float h = (i % 2 == 0) ? 2.15f : 1.45f;
            float yBob = 0.25f * (float) Math.sin(t * 1.8f + i);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(rad, yBob, 0.0);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0f));
            drawTranslucentBox(m, vc, 0.18f, h, 0.18f, 0.62f, 0.95f, 1.0f, 0.52f);
            drawTranslucentBox(m, vc, 0.09f, h * 1.25f, 0.09f, 0.95f, 1.0f, 1.0f, 0.62f);
            m.pop();
        }
        m.pop();
        // Twin hexagonal frost rings
        drawOrbitalRingSeg(m, vc, -t * 0.7f, 0.0f, 2.85f, 0.08f, 0.05f, 6, 0.52f, 0.92f, 1.0f, 0.48f);
        drawOrbitalRingSeg(m, vc, t * 0.7f, 0.0f, 3.35f, 0.06f, 0.04f, 6, 0.85f, 0.98f, 1.0f, 0.36f);
    }

    // 10. CHROMATIC NEXUS (Otherworldly - Prismatic Cave: 7x7x7 Real-Time Rainbow Polyhedron)
    private static void renderChromaticNexus(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        float[] c1 = hsvToRgb((t * 0.18f) % 1.0f, 0.85f, 1.0f);
        float[] c2 = hsvToRgb((t * 0.18f + 0.33f) % 1.0f, 0.85f, 1.0f);
        float[] c3 = hsvToRgb((t * 0.18f + 0.66f) % 1.0f, 0.85f, 1.0f);

        drawOrbitalRingSeg(m, vc, t * 1.2f, 35.0f, 1.95f * pulse, 0.07f, 0.06f, 12, c1[0], c1[1], c1[2], 0.52f);
        drawOrbitalRingSeg(m, vc, -t * 1.0f, -45.0f, 2.75f, 0.07f, 0.06f, 16, c2[0], c2[1], c2[2], 0.46f);
        drawOrbitalRingSeg(m, vc, t * 0.8f, 75.0f, 3.45f, 0.06f, 0.05f, 18, c3[0], c3[1], c3[2], 0.40f);

        // 12 rainbow prism shards orbiting on 3 inclined planes
        m.push();
        m.translate(0.5, 0.5, 0.5);
        for (int i = 0; i < 12; i++) {
            float[] sc = hsvToRgb((t * 0.2f + i / 12.0f) % 1.0f, 0.80f, 1.0f);
            float a = t * 1.1f + (float) (i * Math.PI / 6.0);
            float rad = 2.4f + (i % 3) * 0.55f;
            float sy = (float) Math.sin(a * 2.0f + i) * 1.35f;
            m.push();
            m.translate((float) Math.cos(a) * rad, sy, (float) Math.sin(a) * rad);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 2.5f + i));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45.0f));
            drawTranslucentBox(m, vc, 0.14f, 0.38f, 0.14f, sc[0], sc[1], sc[2], 0.60f);
            m.pop();
        }
        m.pop();
    }

    // 11. SOVEREIGN AURORA (Otherworldly - Gilded Cave: 7x7x7 Seraphic Golden Wings & Royal Halo)
    private static void renderSovereignAurora(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        // 6 enormous sweeping golden-white seraphic wings fanning outward to 3.7 blocks
        for (int w = 0; w < 6; w++) {
            float yaw = t * 0.35f + (float) (w * Math.PI / 3.0);
            float flap = 14.0f * (float) Math.sin(t * 2.2f + w * 0.7f);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(yaw));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(18.0f + flap));
            for (int feather = 0; feather < 4; feather++) {
                float dist = 1.15f + feather * 0.68f;
                float len = 1.35f - feather * 0.18f;
                m.push();
                m.translate(dist, feather * 0.25f, 0.0);
                drawTranslucentBox(m, vc, 0.28f, len * 0.5f, 0.08f, 1.0f, 0.88f - feather * 0.06f, 0.28f + feather * 0.15f, 0.52f - feather * 0.06f);
                m.pop();
            }
            m.pop();
        }
        m.pop();

        // Majestic elevated golden royal halo at Y + 2.5
        m.push();
        m.translate(0.0, 2.45, 0.0);
        drawOrbitalRingSeg(m, vc, t * 0.9f, 0.0f, 2.55f * pulse, 0.09f, 0.07f, 24, 1.0f, 0.92f, 0.42f, 0.60f);
        m.pop();
    }

    // 12. ZENITH CORE (Zenith - Ultimate 8x8x8 Double-Helix DNA + Triple Astrolabe + 8-Obelisk Crown)
    private static void renderZenithCore(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        // 3 gigantic intersecting cosmic astrolabe rings (up to 7.6 blocks wide!)
        drawOrbitalRingSeg(m, vc, t * 1.1f, 25.0f, 2.25f * pulse, 0.07f, 0.06f, 24, 0.35f, 1.0f, 0.88f, 0.52f);
        drawOrbitalRingSeg(m, vc, -t * 0.9f, -48.0f, 3.05f, 0.07f, 0.05f, 28, 0.88f, 1.0f, 0.98f, 0.44f);
        drawOrbitalRingSeg(m, vc, t * 0.65f, 70.0f, 3.80f, 0.06f, 0.05f, 32, 0.18f, 0.95f, 0.78f, 0.36f);

        m.push();
        m.translate(0.5, 0.5, 0.5);

        // 8-block-tall cosmic double-helix DNA energy ribbons
        for (int step = -12; step <= 12; step++) {
            float y = step * 0.32f; // -3.84 to +3.84 (~8 blocks tall!)
            float angle = t * 2.2f + step * 0.42f;
            float rad = 0.85f + 0.25f * (float) Math.cos(step * 0.25f);
            for (int strand = 0; strand < 2; strand++) {
                float sa = angle + (float) (strand * Math.PI);
                m.push();
                m.translate((float) Math.cos(sa) * rad, y, (float) Math.sin(sa) * rad);
                drawTranslucentBox(m, vc, 0.12f, 0.16f, 0.12f, strand == 0 ? 0.32f : 0.95f, 1.0f, strand == 0 ? 0.88f : 1.0f, 0.58f);
                m.pop();
            }
        }

        // 8 orbiting grand crystalline obelisk pillars in a wide cosmic crown (r = 3.25)
        for (int i = 0; i < 8; i++) {
            float a = -t * 0.55f + (float) (i * Math.PI * 0.25);
            float sy = 0.55f * (float) Math.sin(t * 2.0f + i * 1.2f);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(3.25f, sy, 0.0);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 1.5f + i));
            drawTranslucentBox(m, vc, 0.14f, 0.95f, 0.14f, 0.42f, 1.0f, 0.90f, 0.54f);
            drawTranslucentBox(m, vc, 0.08f, 1.25f, 0.08f, 1.0f, 1.0f, 1.0f, 0.60f);
            m.pop();
        }
        m.pop();
    }

    private static void drawSquareFrame(MatrixStack m, VertexConsumer vc, float half, float thick, float r, float g, float b, float a) {
        m.push(); m.translate(0, half, 0); drawTranslucentBox(m, vc, half + thick, thick, thick, r, g, b, a); m.pop();
        m.push(); m.translate(0, -half, 0); drawTranslucentBox(m, vc, half + thick, thick, thick, r, g, b, a); m.pop();
        m.push(); m.translate(half, 0, 0); drawTranslucentBox(m, vc, thick, half, thick, r, g, b, a); m.pop();
        m.push(); m.translate(-half, 0, 0); drawTranslucentBox(m, vc, thick, half, thick, r, g, b, a); m.pop();
    }

    private static float[] hsvToRgb(float h, float s, float v) {
        int i = (int) Math.floor(h * 6.0f);
        float f = h * 6.0f - i;
        float p = v * (1.0f - s);
        float q = v * (1.0f - f * s);
        float tv = v * (1.0f - (1.0f - f) * s);
        return switch (i % 6) {
            case 0 -> new float[]{v, tv, p};
            case 1 -> new float[]{q, v, p};
            case 2 -> new float[]{p, v, tv};
            case 3 -> new float[]{p, q, v};
            case 4 -> new float[]{tv, p, v};
            default -> new float[]{v, p, q};
        };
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
        drawOrbitalRingSeg(matrices, vc, spinRad, tiltDeg, radius, thickness, thickness, 12, r, g, b, a);
    }

    private static void drawOrbitalRingSeg(
            MatrixStack matrices, VertexConsumer vc,
            float spinRad, float tiltDeg, float radius, float radThick, float vertThick, int segments,
            float r, float g, float b, float a
    ) {
        float segHalfLen = (float) (Math.PI * radius / segments) * 0.96f;
        matrices.push();
        matrices.translate(0.5, 0.5, 0.5);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(tiltDeg));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(spinRad));
        for (int i = 0; i < segments; i++) {
            float angle = (float) (2.0 * Math.PI * i / segments);
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(angle));
            matrices.translate(radius, 0.0, 0.0);
            drawTranslucentBox(matrices, vc, radThick, vertThick, segHalfLen, r, g, b, a);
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
