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
        return 256;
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

        int baseColor = variant == OreVariant.NORMAL
                ? def.hudColor()
                : (0xFF000000 | RngOreBlock.getVariantTintRgb(def.hudColor(), variant, def.id()));

        float r = ((baseColor >> 16) & 0xFF) / 255.0f;
        float g = ((baseColor >> 8) & 0xFF) / 255.0f;
        float b = (baseColor & 0xFF) / 255.0f;

        // True Additive Neon Bloom buffer (GL_SRC_ALPHA, GL_ONE) — looks godly in vanilla & Iris Shaders!
        VertexConsumer consumer = vertexConsumers.getBuffer(NeonRenderLayers.NEON_BLOOM);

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

        // === Unfathomable / Otherworldly / Zenith / Imaginary (#1 BIGGEST!): COLOSSAL 10x10 to 22x22 SPECTACLES! ===
        float macroScale;
        if (tierOrd >= OreTier.IMAGINARY.ordinal()) {
            macroScale = 2.75f; // ~22x22x22 pinnacle Imaginary spectacle (#1 best tier!)
        } else if (tierOrd >= OreTier.ZENITH.ordinal()) {
            macroScale = 2.30f; // ~18x18x18 colossal Zenith spectacle!
        } else if (tierOrd >= OreTier.OTHERWORLDLY.ordinal()) {
            macroScale = 2.00f; // ~15x15x15 colossal Otherworldly spectacle!
        } else {
            macroScale = 1.35f; // ~9x9x9 - 10x10x10 Unfathomable spectacle!
        }

        matrices.push();
        matrices.translate(0.5, 0.5, 0.5);
        matrices.scale(macroScale, macroScale, macroScale);
        matrices.translate(-0.5, -0.5, -0.5);

        switch (def.id()) {
            case "exdeus" -> renderExdeus(matrices, consumer, time, pulse);
            case "retina" -> renderRetina(matrices, consumer, time, pulse);
            case "chrysalis" -> renderChrysalis(matrices, consumer, time, pulse);
            case "machina" -> renderMachina(matrices, consumer, time, pulse);
            case "unstable_megacore" -> renderUnstableMegacore(matrices, consumer, time, pulse);
            case "infinictrite" -> renderInfinictrite(matrices, consumer, time, pulse);
            case "fiction" -> renderFiction(matrices, consumer, time, pulse);
            case "geode_leviathan" -> renderGeodeLeviathan(matrices, consumer, time, pulse);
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
            case "gaia_monolith" -> renderGaiaMonolith(matrices, consumer, time, pulse);
            case "umbral_citadel" -> renderUmbralCitadel(matrices, consumer, time, pulse);
            case "world_tree_heart" -> renderWorldTreeHeart(matrices, consumer, time, pulse);
            case "aether_genesis" -> renderAetherGenesis(matrices, consumer, time, pulse);
            case "terranova_zenith" -> renderTerranovaZenith(matrices, consumer, time, pulse);
            case "zenith_core" -> renderZenithCore(matrices, consumer, time, pulse);
            case "sylvan_monolith" -> renderSylvanMonolith(matrices, consumer, time, pulse);
            case "pyroclasm_heart" -> renderPyroclasmHeart(matrices, consumer, time, pulse);
            case "crimson_sanctum" -> renderCrimsonSanctum(matrices, consumer, time, pulse);
            case "ivory_ascension" -> renderIvoryAscension(matrices, consumer, time, pulse);
            case "tectonic_core" -> renderTectonicCore(matrices, consumer, time, pulse);
            case "solar_crucible" -> renderSolarCrucible(matrices, consumer, time, pulse);
            case "core_cataclysm" -> renderCoreCataclysm(matrices, consumer, time, pulse);
            case "hyperion_eclipse" -> renderHyperionEclipse(matrices, consumer, time, pulse);
            case "solaris_imperium" -> renderSolarisImperium(matrices, consumer, time, pulse);
            case "amethyst_sanctum" -> renderAmethystSanctum(matrices, consumer, time, pulse);
            case "prism_singularity" -> renderPrismSingularity(matrices, consumer, time, pulse);
            case "aurelian_vault" -> renderAurelianVault(matrices, consumer, time, pulse);
            default -> renderColoredSculpture(matrices, consumer, time, pulse, r, g, b, hiR, hiG, hiB);
        }

        // Extra per-ore colored variant aura ring when an Unfathomable+ ore is Ionized or Spectral!
        if (variant != OreVariant.NORMAL) {
            drawOrbitalRing(matrices, consumer, time * 1.3f, 28.0f, 3.4f, 0.14f, r, g, b, 0.55f);
            if (variant == OreVariant.SPECTRAL) {
                drawOrbitalRing(matrices, consumer, -time * 1.6f, -42.0f, 3.8f, 0.16f, hiR, hiG, hiB, 0.65f);
            }
        }

        matrices.pop();
    }

    // Dynamic bespoke colored centerpiece for the 12 new v2.4.0 Unfathomable & Otherworldly ores!
    private static void renderColoredSculpture(MatrixStack m, VertexConsumer vc, float t, float pulse,
                                               float r, float g, float b, float hiR, float hiG, float hiB) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.8f));
        m.multiply(RotationAxis.POSITIVE_X.rotation(t * 0.4f));
        drawTranslucentCube(m, vc, 0.95f * pulse, hiR, hiG, hiB, 0.58f);
        drawTranslucentCube(m, vc, 1.45f, r, g, b, 0.25f);
        m.pop();
        drawOrbitalRing(m, vc, t * 1.1f, 35.0f, 2.35f * pulse, 0.14f, r, g, b, 0.52f);
        drawOrbitalRing(m, vc, -t * 0.9f, -55.0f, 2.85f, 0.11f, hiR, hiG, hiB, 0.44f);
        drawOrbitingShards(m, vc, t * 1.2f, 6, 2.5f, 0.7f, 0.18f, 0.55f, hiR, hiG, hiB, 0.65f);
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(-t * 1.4f));
        drawTranslucentBox(m, vc, 0.22f, 3.4f * pulse, 0.22f, hiR, hiG, hiB, 0.42f);
        m.pop();
    }

    // === NEW 1. EXDEUS (Unfathomable - 8-block Divine Golden-White Greatsword of Light) ===
    private static void renderExdeus(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5 + 0.18 * Math.sin(t * 1.5f), 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.45f));

        // Giant gleaming vertical blade (-3.6 to +1.8) + radiant aura sheath
        drawTranslucentBox(m, vc, 0.24f, 2.75f, 0.08f, 1.0f, 0.99f, 0.90f, 0.72f);
        drawTranslucentBox(m, vc, 0.44f * pulse, 2.55f, 0.14f, 1.0f, 0.88f, 0.35f, 0.28f);
        // Tapered sword tip (-4.2 to -3.6)
        m.push(); m.translate(0.0, -3.15, 0.0);
        drawTranslucentBox(m, vc, 0.12f, 0.65f, 0.06f, 1.0f, 1.0f, 0.95f, 0.75f);
        m.pop();

        // Wide ornate golden crossguard at Y + 1.85 (4.4 blocks wide!)
        m.push(); m.translate(0.0, 1.85, 0.0);
        drawTranslucentBox(m, vc, 2.2f, 0.20f, 0.22f, 1.0f, 0.84f, 0.22f, 0.65f);
        drawTranslucentBox(m, vc, 0.42f * pulse, 0.42f * pulse, 0.32f, 1.0f, 0.98f, 0.82f, 0.72f);
        // Swept wing tips on crossguard
        m.push(); m.translate(-2.25, 0.28, 0.0); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(25.0f));
        drawTranslucentBox(m, vc, 0.55f, 0.14f, 0.14f, 1.0f, 0.92f, 0.45f, 0.58f); m.pop();
        m.push(); m.translate(2.25, 0.28, 0.0); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-25.0f));
        drawTranslucentBox(m, vc, 0.55f, 0.14f, 0.14f, 1.0f, 0.92f, 0.45f, 0.58f); m.pop();
        m.pop();

        // Hilt & radiant pommel (+2.0 to +3.4)
        m.push(); m.translate(0.0, 2.65, 0.0);
        drawTranslucentBox(m, vc, 0.14f, 0.65f, 0.14f, 0.95f, 0.78f, 0.25f, 0.62f);
        m.translate(0.0, 0.75, 0.0); m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0f));
        drawTranslucentBox(m, vc, 0.32f, 0.32f, 0.24f, 1.0f, 1.0f, 0.85f, 0.75f);
        m.pop();

        // 10 ascending golden light feathers floating around the blade
        for (int i = 0; i < 10; i++) {
            float a = t * 0.7f + (float) (i * Math.PI * 0.2);
            float rad = 1.35f + (i % 3) * 0.65f;
            float fy = -3.0f + ((t * 0.8f + i * 0.65f) % 6.2f);
            m.push();
            m.translate((float) Math.cos(a) * rad, fy, (float) Math.sin(a) * rad);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            drawTranslucentBox(m, vc, 0.08f, 0.36f, 0.04f, 1.0f, 0.95f, 0.60f, 0.55f);
            m.pop();
        }
        m.pop();
    }

    // === NEW 2. RETINA (Otherworldly - 7-block All-Seeing Crimson Cosmic Eye) ===
    private static void renderRetina(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.35f));

        // Almond-shaped glowing sclera upper & lower eyelids (width 6.8 blocks!)
        for (int k = -8; k <= 8; k++) {
            float frac = k / 8.0f; // -1..1
            float x = frac * 3.4f;
            float arch = (1.0f - frac * frac) * 1.95f;
            float thick = (1.0f - Math.abs(frac) * 0.6f) * 0.22f;
            // Upper eyelid
            m.push(); m.translate(x, arch, 0.0);
            drawTranslucentBox(m, vc, 0.26f, thick, 0.16f, 1.0f, 0.88f, 0.92f, 0.62f);
            m.pop();
            // Lower eyelid
            m.push(); m.translate(x, -arch, 0.0);
            drawTranslucentBox(m, vc, 0.26f, thick, 0.16f, 1.0f, 0.88f, 0.92f, 0.62f);
            m.pop();
        }

        // Vivid spinning crimson-amber iris ring (16 segments in XY plane)
        for (int i = 0; i < 16; i++) {
            float a = t * 1.4f + (float) (i * Math.PI / 8.0);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Z.rotation(a));
            m.translate(1.18f * pulse, 0.0, 0.0);
            drawTranslucentBox(m, vc, 0.24f, 0.28f, 0.14f, 1.0f, 0.16f + 0.25f * (i % 2), 0.32f, 0.68f);
            m.pop();
        }

        // Pitch-black dilating vertical slit pupil
        float dilate = 0.22f + 0.12f * (float) Math.sin(t * 2.2f);
        drawTranslucentBox(m, vc, dilate, 0.92f, 0.28f, 0.03f, 0.01f, 0.04f, 0.95f);

        // 8 waving crimson optic-nerve tendrils streaming behind & around
        for (int i = 0; i < 8; i++) {
            float a = (float) (i * Math.PI * 0.25);
            for (int seg = 1; seg <= 4; seg++) {
                float dist = 1.6f + seg * 0.55f;
                float wave = 0.25f * (float) Math.sin(t * 2.6f + i + seg);
                m.push();
                m.translate((float) Math.cos(a) * dist, (float) Math.sin(a) * dist * 0.65f + wave, -0.4f - seg * 0.38f);
                drawTranslucentBox(m, vc, 0.12f, 0.12f, 0.28f, 0.95f, 0.12f, 0.35f, 0.48f - seg * 0.07f);
                m.pop();
            }
        }
        m.pop();
    }

    // === NEW 3. CHRYSALIS (Unfathomable - 8-block Flapping Cosmic Butterfly) ===
    private static void renderChrysalis(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5 + 0.25 * Math.sin(t * 1.8f), 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.3f));

        // Central luminous crystalline cocoon body
        drawTranslucentBox(m, vc, 0.28f, 1.35f, 0.28f, 1.0f, 0.90f, 1.0f, 0.72f);

        // Left & Right giant flapping stained-glass butterfly wings (spanning 8 blocks!)
        float flapDeg = 26.0f * (float) Math.sin(t * 2.4f);
        for (int side = -1; side <= 1; side += 2) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (16.0f + flapDeg)));
            // Upper forewing (3 stepped iridescent panels reaching X = +/-3.9)
            for (int p = 0; p < 3; p++) {
                float wx = side * (1.05f + p * 1.05f);
                float wy = 0.65f + p * 0.58f;
                float wh = 0.95f - p * 0.12f;
                m.push();
                m.translate(wx, wy, 0.0);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 18.0f));
                drawTranslucentBox(m, vc, 0.56f, wh, 0.06f, 1.0f - p * 0.22f, 0.32f + p * 0.25f, 0.95f, 0.50f);
                m.pop();
            }
            // Lower hindwing (2 sweeping cyan-violet panels)
            for (int p = 0; p < 2; p++) {
                float wx = side * (0.95f + p * 0.95f);
                float wy = -0.85f - p * 0.45f;
                m.push();
                m.translate(wx, wy, 0.0);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-side * 22.0f));
                drawTranslucentBox(m, vc, 0.50f, 0.72f - p * 0.12f, 0.06f, 0.35f + p * 0.2f, 0.88f, 1.0f, 0.46f);
                m.pop();
            }
            m.pop();
        }

        // 12 drifting iridescent pollen sparkles
        for (int i = 0; i < 12; i++) {
            float a = t * 0.55f + (float) (i * Math.PI / 6.0);
            float rad = 1.8f + (i % 3) * 0.85f;
            float py = (float) Math.sin(t * 1.6f + i * 1.1f) * 1.8f;
            m.push();
            m.translate((float) Math.cos(a) * rad, py, (float) Math.sin(a) * rad);
            drawTranslucentCube(m, vc, 0.10f, 1.0f, 0.85f, 1.0f, 0.65f);
            m.pop();
        }
        m.pop();
    }

    // === NEW 4. MACHINA (Otherworldly - 7-block Interlocking Golden Clockwork Gears) ===
    private static void renderMachina(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        // 3 giant perpendicular interlocking toothed gears (radius 2.8, 2.3, 3.2)
        drawClockworkGear(m, vc, t * 0.85f, 0.0f, 0.0f, 2.85f, 12, 1.0f, 0.74f, 0.18f, 0.58f);
        drawClockworkGear(m, vc, -t * 1.15f, 90.0f, 0.0f, 2.35f, 10, 0.25f, 0.92f, 1.0f, 0.52f);
        drawClockworkGear(m, vc, t * 0.65f, 0.0f, 90.0f, 3.25f, 14, 0.95f, 0.58f, 0.12f, 0.48f);

        // Glowing cyan central driveshaft axes
        m.push();
        m.translate(0.5, 0.5, 0.5);
        drawTranslucentBox(m, vc, 3.6f, 0.10f, 0.10f, 0.35f, 0.95f, 1.0f, 0.55f);
        drawTranslucentBox(m, vc, 0.10f, 3.6f, 0.10f, 0.35f, 0.95f, 1.0f, 0.55f);
        drawTranslucentBox(m, vc, 0.10f, 0.10f, 3.6f, 0.35f, 0.95f, 1.0f, 0.55f);
        m.pop();
    }

    private static void drawClockworkGear(MatrixStack m, VertexConsumer vc, float spin, float rotX, float rotZ, float r, int teeth, float cr, float cg, float cb, float a) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rotX));
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rotZ));
        m.multiply(RotationAxis.POSITIVE_Y.rotation(spin));
        // Gear rim + protruding teeth + 4 inner spokes
        float segHalf = (float) (Math.PI * r / teeth) * 0.92f;
        for (int i = 0; i < teeth; i++) {
            float ang = (float) (2.0 * Math.PI * i / teeth);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(ang));
            m.translate(r, 0.0, 0.0);
            drawTranslucentBox(m, vc, 0.16f, 0.12f, segHalf, cr, cg, cb, a);
            m.translate(0.32, 0.0, 0.0);
            drawTranslucentBox(m, vc, 0.20f, 0.12f, segHalf * 0.48f, Math.min(1.0f, cr + 0.18f), Math.min(1.0f, cg + 0.18f), cb, a + 0.1f);
            m.pop();
        }
        drawTranslucentBox(m, vc, r, 0.08f, 0.10f, cr, cg, cb, a * 0.8f);
        drawTranslucentBox(m, vc, 0.10f, 0.08f, r, cr, cg, cb, a * 0.8f);
        m.pop();
    }

    // === NEW 5. UNSTABLE MEGACORE (Otherworldly - 7-block Reciprocating Meltdown Reactor) ===
    private static void renderUnstableMegacore(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        // Violently jittering white-hot reactor core
        float jx = 0.08f * (float) Math.sin(t * 17.0f);
        float jy = 0.08f * (float) Math.cos(t * 19.0f);
        m.push();
        m.translate(jx, jy, 0.0);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 3.0f));
        drawTranslucentCube(m, vc, 0.95f * pulse, 1.0f, 0.94f, 0.72f, 0.75f);
        drawTranslucentCube(m, vc, 1.35f * (2.0f - pulse), 1.0f, 0.32f, 0.08f, 0.34f);
        m.pop();

        // 6 heavy reciprocating containment pistons slamming in & out on +/-X, +/-Y, +/-Z!
        int[][] dirs = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        for (int i = 0; i < 6; i++) {
            float stroke = 2.05f + 0.95f * (float) Math.abs(Math.sin(t * 2.6f + i * 0.52f));
            float px = dirs[i][0] * stroke;
            float py = dirs[i][1] * stroke;
            float pz = dirs[i][2] * stroke;
            m.push();
            m.translate(px, py, pz);
            boolean xAx = dirs[i][0] != 0, yAx = dirs[i][1] != 0;
            float hx = xAx ? 0.35f : 0.72f;
            float hy = yAx ? 0.35f : 0.72f;
            float hz = (!xAx && !yAx) ? 0.35f : 0.72f;
            // Heavy armored piston head
            drawTranslucentBox(m, vc, hx, hy, hz, 0.35f, 0.14f, 0.12f, 0.68f);
            // Glowing hazard rim
            drawTranslucentBox(m, vc, hx * 1.12f, hy * 1.12f, hz * 1.12f, 1.0f, 0.38f, 0.06f, 0.36f);
            m.pop();

            // Crackling plasma containment beam from core to piston
            m.push();
            m.translate(px * 0.5f, py * 0.5f, pz * 0.5f);
            drawTranslucentBox(m, vc, xAx ? stroke * 0.5f : 0.10f, yAx ? stroke * 0.5f : 0.10f, (!xAx && !yAx) ? stroke * 0.5f : 0.10f,
                    1.0f, 0.78f, 0.25f, 0.55f);
            m.pop();
        }
        m.pop();
    }

    // === NEW 6. INFINICTRITE (Imaginary - Colossal 8.5-block 3D Infinity Lemniscate Ribbon) ===
    private static void renderInfinictrite(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.4f));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(15.0f * (float) Math.sin(t * 0.6f)));

        // True 3D Bernoulli Lemniscate (infinity symbol) spanning 8.4 blocks wide!
        float scale = 4.15f;
        int steps = 36;
        for (int i = 0; i < steps; i++) {
            float u = (float) (2.0 * Math.PI * i / steps);
            float sinU = (float) Math.sin(u);
            float cosU = (float) Math.cos(u);
            float denom = 1.0f + sinU * sinU;
            float x = scale * cosU / denom;
            float y = scale * sinU * cosU / denom * 1.35f;
            float z = (float) Math.sin(u * 2.0f) * 0.55f;

            float wave = (float) Math.sin(u * 2.0f - t * 3.0f) * 0.5f + 0.5f;
            m.push();
            m.translate(x, y, z);
            m.multiply(RotationAxis.POSITIVE_Z.rotation(u + t));
            drawTranslucentBox(m, vc, 0.28f, 0.18f, 0.18f, 0.40f + wave * 0.55f, 0.85f + wave * 0.15f, 1.0f, 0.60f);
            m.pop();
        }

        // Twin blazing white-gold star comets racing along the infinity loop!
        for (int c = 0; c < 2; c++) {
            float u = t * 1.9f + (float) (c * Math.PI);
            float sinU = (float) Math.sin(u);
            float cosU = (float) Math.cos(u);
            float denom = 1.0f + sinU * sinU;
            float x = scale * cosU / denom;
            float y = scale * sinU * cosU / denom * 1.35f;
            float z = (float) Math.sin(u * 2.0f) * 0.55f;
            m.push();
            m.translate(x, y, z);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 4.0f));
            drawTranslucentCube(m, vc, 0.42f * pulse, 1.0f, 1.0f, 1.0f, 0.85f);
            m.pop();
        }
        m.pop();
    }

    // === NEW 7. FICTION (Imaginary - 7-block Monochrome Glitching 4D Tesseract & Reality Pages) ===
    private static void renderFiction(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);

        // Outer rotating stark-white wireframe cube (4.6x4.6x4.6)
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.5f));
        m.multiply(RotationAxis.POSITIVE_X.rotation(t * 0.35f));
        drawWireframeCube(m, vc, 2.30f, 0.06f, 1.0f, 1.0f, 1.0f, 0.68f);
        // Inner counter-rotating neon-magenta wireframe cube (1.25x1.25x1.25)
        m.multiply(RotationAxis.POSITIVE_Y.rotation(-t * 1.3f));
        m.multiply(RotationAxis.POSITIVE_Z.rotation(t * 0.9f));
        drawWireframeCube(m, vc, 1.25f * pulse, 0.055f, 1.0f, 0.22f, 0.95f, 0.72f);
        drawTranslucentCube(m, vc, 0.58f, 0.04f, 0.04f, 0.06f, 0.92f);
        m.pop();

        // 10 floating white/black/magenta "storybook reality pages" drifting around r = 3.3
        for (int i = 0; i < 10; i++) {
            float a = -t * 0.45f + (float) (i * Math.PI * 0.2);
            float rad = 2.85f + (i % 2) * 0.75f;
            float py = (float) Math.sin(t * 1.4f + i * 1.3f) * 1.9f;
            m.push();
            m.translate((float) Math.cos(a) * rad, py, (float) Math.sin(a) * rad);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a + t));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(25.0f));
            boolean glitch = ((int) (t * 8.0f + i) % 7 == 0);
            if (glitch) {
                drawTranslucentBox(m, vc, 0.42f, 0.55f, 0.04f, 1.0f, 0.18f, 0.95f, 0.72f);
            } else {
                drawTranslucentBox(m, vc, 0.36f, 0.50f, 0.03f, 0.96f, 0.96f, 1.0f, 0.58f);
            }
            m.pop();
        }
        m.pop();
    }

    private static void drawWireframeCube(MatrixStack m, VertexConsumer vc, float h, float th, float r, float g, float b, float a) {
        // 4 vertical edges
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                m.push(); m.translate(sx * h, 0, sz * h);
                drawTranslucentBox(m, vc, th, h + th, th, r, g, b, a);
                m.pop();
            }
        }
        // 4 X edges & 4 Z edges
        for (int sy = -1; sy <= 1; sy += 2) {
            for (int s = -1; s <= 1; s += 2) {
                m.push(); m.translate(0, sy * h, s * h);
                drawTranslucentBox(m, vc, h, th, th, r, g, b, a);
                m.pop();
                m.push(); m.translate(s * h, sy * h, 0);
                drawTranslucentBox(m, vc, th, th, h, r, g, b, a);
                m.pop();
            }
        }
    }

    // === NEW 8. GEODE LEVIATHAN (Otherworldly - Geode Cave: 8-block Coiling Amethyst Serpent) ===
    private static void renderGeodeLeviathan(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        // 24-segment glowing crystalline amethyst dragon/serpent coiling in a 3D helix!
        int segs = 24;
        for (int i = 0; i < segs; i++) {
            float frac = i / (float) (segs - 1); // 0 = head, 1 = tail
            float angle = t * 1.45f - frac * 5.2f;
            float rad = 2.15f + 1.35f * (float) Math.sin(frac * Math.PI);
            float y = (float) Math.cos(angle * 0.7f + frac * 3.0f) * 2.35f;
            float sx = (float) Math.cos(angle) * rad;
            float sz = (float) Math.sin(angle) * rad;
            float size = (1.0f - frac * 0.72f) * 0.42f;

            m.push();
            m.translate(sx, y, sz);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(-angle));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(45.0f));
            if (i == 0) {
                // Horned crystalline serpent head
                drawTranslucentBox(m, vc, 0.48f, 0.44f, 0.65f, 0.95f, 0.62f, 1.0f, 0.78f);
                drawTranslucentBox(m, vc, 0.14f, 0.78f, 0.14f, 1.0f, 0.95f, 1.0f, 0.75f);
            } else {
                float cr = 0.68f + (1.0f - frac) * 0.28f;
                float cg = 0.20f + (i % 2) * 0.15f;
                drawTranslucentBox(m, vc, size, size, size * 1.35f, cr, cg, 1.0f, 0.60f - frac * 0.15f);
            }
            m.pop();
        }
        m.pop();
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

    // 9. CRYO MONARCH (Unfathomable - Frozen Cave: 7-block Giant 3D Branched Snowflake & Ice Crown)
    private static void renderCryoMonarch(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.45f));
        // Giant 6-armed branched 3D crystalline snowflake (diameter 7.0 blocks!)
        for (int arm = 0; arm < 6; arm++) {
            float a = (float) (arm * Math.PI / 3.0);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            // Main frost arm
            m.push(); m.translate(1.85f, 0.0, 0.0);
            drawTranslucentBox(m, vc, 1.75f, 0.12f, 0.14f, 0.65f, 0.96f, 1.0f, 0.60f);
            m.pop();
            // Twin V-branches on each arm
            for (int side = -1; side <= 1; side += 2) {
                m.push();
                m.translate(2.25f, 0.0, side * 0.52f);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -45.0f));
                drawTranslucentBox(m, vc, 0.85f, 0.10f, 0.10f, 0.88f, 1.0f, 1.0f, 0.55f);
                m.pop();
            }
            // Tall vertical icicle spire at each tip
            m.push();
            m.translate(3.35f, 0.25f * (float) Math.sin(t * 2.0f + arm), 0.0);
            drawTranslucentBox(m, vc, 0.16f, 1.85f, 0.16f, 0.55f, 0.92f, 1.0f, 0.54f);
            m.pop();
            m.pop();
        }
        m.pop();
    }

    // 10. CHROMATIC NEXUS (Otherworldly - Prismatic Cave: 7-block Twin Inverted Rainbow Pyramids / Hourglass)
    private static void renderChromaticNexus(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        // Twin stepped 4-sided rainbow pyramids meeting tip-to-tip like a colossal cosmic hourglass!
        for (int dir = -1; dir <= 1; dir += 2) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.75f * dir));
            for (int tier = 1; tier <= 6; tier++) {
                float y = dir * (0.45f + tier * 0.52f);
                float halfW = tier * 0.46f;
                float[] rgb = hsvToRgb((t * 0.22f + tier * 0.14f) % 1.0f, 0.85f, 1.0f);
                m.push();
                m.translate(0.0, y, 0.0);
                // Hollow square pyramid layer (4 glowing rainbow edges)
                drawSquareFrameHoriz(m, vc, halfW, 0.11f, rgb[0], rgb[1], rgb[2], 0.58f);
                m.pop();
            }
            m.pop();
        }
        // Central white-prism nexus diamond
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 2.0f));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(45.0f));
        drawTranslucentCube(m, vc, 0.55f * pulse, 1.0f, 1.0f, 1.0f, 0.80f);
        m.pop();
        m.pop();
    }

    private static void drawSquareFrameHoriz(MatrixStack m, VertexConsumer vc, float half, float thick, float r, float g, float b, float a) {
        m.push(); m.translate(0, 0, half); drawTranslucentBox(m, vc, half + thick, thick, thick, r, g, b, a); m.pop();
        m.push(); m.translate(0, 0, -half); drawTranslucentBox(m, vc, half + thick, thick, thick, r, g, b, a); m.pop();
        m.push(); m.translate(half, 0, 0); drawTranslucentBox(m, vc, thick, thick, half, r, g, b, a); m.pop();
        m.push(); m.translate(-half, 0, 0); drawTranslucentBox(m, vc, thick, thick, half, r, g, b, a); m.pop();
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

    // NATURA 1. GAIA MONOLITH (Unfathomable - Surging Emerald Root Pillars & Floating Earth Obelisk)
    private static void renderGaiaMonolith(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.35f));
        drawTranslucentBox(m, vc, 0.55f, 2.85f, 0.55f, 0.25f, 0.95f, 0.58f, 0.62f);
        for (int i = 0; i < 6; i++) {
            float a = (float) (i * Math.PI / 3.0);
            for (int seg = 0; seg < 5; seg++) {
                float r = 1.0f + seg * 0.55f;
                float y = -2.2f + seg * 1.05f + 0.2f * (float) Math.sin(t * 2.0f + i + seg);
                m.push();
                m.multiply(RotationAxis.POSITIVE_Y.rotation(a + seg * 0.22f));
                m.translate(r, y, 0.0);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-25.0f));
                drawTranslucentBox(m, vc, 0.22f, 0.58f, 0.22f, 0.35f, 0.98f, 0.62f, 0.54f);
                m.pop();
            }
        }
        m.pop();
    }

    // NATURA 2. WORLD TREE HEART (Otherworldly - 15x15 Golden World Tree Crown & Falling Golden Leaves)
    private static void renderWorldTreeHeart(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        drawTranslucentCube(m, vc, 0.85f * pulse, 1.0f, 0.92f, 0.42f, 0.72f);
        // 6 sweeping golden-white world tree branches arching outward & upward
        for (int b = 0; b < 6; b++) {
            float yaw = t * 0.3f + (float) (b * Math.PI / 3.0);
            for (int s = 1; s <= 5; s++) {
                float f = s / 5.0f;
                float r = 0.7f + f * 2.95f;
                float y = (float) Math.sin(f * Math.PI * 0.85f) * 2.25f;
                m.push();
                m.multiply(RotationAxis.POSITIVE_Y.rotation(yaw + f * 0.35f));
                m.translate(r, y, 0.0);
                drawTranslucentBox(m, vc, 0.26f, 0.18f, 0.22f, 1.0f, 0.88f, 0.35f, 0.58f);
                m.pop();
            }
        }
        // 16 drifting golden leaves raining down around the tree heart
        for (int i = 0; i < 16; i++) {
            float a = t * 0.5f + (float) (i * Math.PI * 0.125);
            float r = 1.6f + (i % 4) * 0.55f;
            float y = 2.8f - ((t * 0.7f + i * 0.45f) % 5.6f);
            m.push();
            m.translate((float) Math.cos(a) * r, y, (float) Math.sin(a) * r);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 2.0f + i));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(35.0f));
            drawTranslucentBox(m, vc, 0.22f, 0.06f, 0.14f, 1.0f, 0.94f, 0.45f, 0.65f);
            m.pop();
        }
        m.pop();
    }

    // NATURA 4. UMBRAL CITADEL (Unfathomable - Floating Fractured Obsidian Fortress Towers)
    private static void renderUmbralCitadel(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.28f));
        // Central dark-violet keep
        drawTranslucentBox(m, vc, 0.72f, 2.2f, 0.72f, 0.16f, 0.06f, 0.28f, 0.78f);
        drawTranslucentBox(m, vc, 0.28f * pulse, 2.95f, 0.28f * pulse, 0.72f, 0.28f, 1.0f, 0.65f);
        // 4 floating battlement citadel towers linked by energy bridges
        for (int i = 0; i < 4; i++) {
            float a = (float) (i * Math.PI * 0.5 + Math.PI * 0.25);
            float yBob = 0.22f * (float) Math.sin(t * 1.6f + i * 1.5f);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(2.55f, yBob, 0.0);
            drawTranslucentBox(m, vc, 0.42f, 1.65f, 0.42f, 0.22f, 0.08f, 0.36f, 0.72f);
            drawTranslucentBox(m, vc, 0.22f, 2.35f, 0.22f, 0.85f, 0.38f, 1.0f, 0.62f);
            m.translate(-1.25f, -0.35f, 0.0);
            drawTranslucentBox(m, vc, 0.95f, 0.08f, 0.16f, 0.75f, 0.30f, 1.0f, 0.50f);
            m.pop();
        }
        m.pop();
    }

    // NATURA 5. AETHER GENESIS (Imaginary - 18x18 Emerald-Gold Creation Prism & Celestial Halos)
    private static void renderAetherGenesis(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        drawOrbitalRingSeg(m, vc, t * 0.9f, 30.0f, 3.4f, 0.08f, 0.06f, 28, 0.32f, 1.0f, 0.78f, 0.55f);
        drawOrbitalRingSeg(m, vc, -t * 0.7f, -60.0f, 3.8f, 0.07f, 0.05f, 32, 1.0f, 0.90f, 0.42f, 0.45f);
        m.push();
        m.translate(0.5, 0.5, 0.5);
        for (int dir = -1; dir <= 1; dir += 2) {
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.6f * dir));
            for (int tier = 1; tier <= 5; tier++) {
                float y = dir * (0.55f + tier * 0.62f);
                float hw = (6 - tier) * 0.42f;
                m.push(); m.translate(0.0, y, 0.0);
                drawSquareFrameHoriz(m, vc, hw, 0.10f, 0.45f, 1.0f, 0.82f, 0.62f);
                m.pop();
            }
            m.pop();
        }
        drawTranslucentCube(m, vc, 0.85f * pulse, 1.0f, 0.98f, 0.82f, 0.82f);
        m.pop();
    }

    // NATURA 3. TERRANOVA ZENITH (Zenith - 20x20 Blazing Planetary Core & Orbiting Molten Rings)
    private static void renderTerranovaZenith(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        drawOrbitalRingSeg(m, vc, t * 1.1f, 20.0f, 2.35f * pulse, 0.12f, 0.07f, 24, 1.0f, 0.78f, 0.22f, 0.60f);
        drawOrbitalRingSeg(m, vc, -t * 0.85f, -45.0f, 3.25f, 0.10f, 0.06f, 28, 1.0f, 0.42f, 0.12f, 0.50f);
        drawOrbitalRingSeg(m, vc, t * 0.6f, 65.0f, 3.85f, 0.08f, 0.05f, 32, 0.45f, 1.0f, 0.65f, 0.40f);
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 1.2f));
        drawTranslucentCube(m, vc, 1.15f * pulse, 1.0f, 0.92f, 0.55f, 0.75f);
        for (int i = 0; i < 8; i++) {
            float a = (float) (i * Math.PI * 0.25);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(2.9f, 0.0, 0.0);
            drawTranslucentBox(m, vc, 0.18f, 2.25f, 0.18f, 1.0f, 0.68f, 0.18f, 0.55f);
            m.pop();
        }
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

    // =========================================================================
    // v2.4.1 — 12 COMPLETELY UNIQUE BESPOKE 3D SCULPTURES (UNFATHOMABLE & OTHERWORLDLY)
    // =========================================================================

    // 1. SYLVAN MONOLITH — Ancient Living Emerald Rune Obelisk & Spiraling Vine Canopy
    private static void renderSylvanMonolith(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.35f));
        // Tapered stepped living stone-emerald obelisk (7 blocks tall!)
        drawTranslucentBox(m, vc, 0.85f, 1.4f, 0.85f, 0.10f, 0.45f, 0.25f, 0.65f);
        m.push(); m.translate(0, 1.85, 0);
        drawTranslucentBox(m, vc, 0.62f, 1.2f, 0.62f, 0.15f, 0.85f, 0.45f, 0.72f); m.pop();
        m.push(); m.translate(0, 3.15, 0);
        drawTranslucentBox(m, vc, 0.32f, 0.8f, 0.32f, 0.65f, 1.0f, 0.80f, 0.82f); m.pop();
        // 4 spiraling emerald vine ribbons climbing around the obelisk
        for (int v = 0; v < 4; v++) {
            float baseAng = v * (float) (Math.PI * 0.5);
            for (int step = 0; step < 12; step++) {
                float frac = step / 11.0f;
                float ang = baseAng + frac * 4.2f + t * 0.9f;
                float rad = 1.65f - frac * 0.65f;
                float y = -2.2f + frac * 5.2f;
                m.push();
                m.translate(Math.cos(ang) * rad, y, Math.sin(ang) * rad);
                m.multiply(RotationAxis.POSITIVE_Y.rotation(-ang));
                drawTranslucentBox(m, vc, 0.18f, 0.32f, 0.18f, 0.22f, 0.98f, 0.52f, 0.70f);
                m.pop();
            }
        }
        // Floating emerald leaf canopy crown at top
        for (int i = 0; i < 6; i++) {
            float a = i * (float) (Math.PI / 3.0) - t * 0.5f;
            m.push();
            m.translate(Math.cos(a) * 1.9, 2.75 + Math.sin(t * 2.0f + i) * 0.2, Math.sin(a) * 1.9);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(-a));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(22f));
            drawTranslucentBox(m, vc, 0.95f, 0.12f, 0.45f, 0.30f, 1.0f, 0.58f, 0.62f);
            m.pop();
        }
        m.pop();
    }

    // 2. PYROCLASM HEART — Jagged Obsidian Ribcage & Violently Pulsing Molten Lava Heart
    private static void renderPyroclasmHeart(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        float beat = 1.0f + (float) Math.pow(Math.max(0, Math.sin(t * 3.8f)), 4) * 0.32f;
        m.push();
        m.translate(0.5, 0.5, 0.5);
        // Blazing pulsing lava heart core
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.7f));
        drawTranslucentBox(m, vc, 0.95f * beat, 1.15f * beat, 0.95f * beat, 1.0f, 0.28f, 0.08f, 0.85f);
        drawTranslucentCube(m, vc, 0.65f * beat, 1.0f, 0.88f, 0.35f, 0.92f);
        m.pop();
        // 6 jagged dark-basalt volcanic ribcage jaws curving around the heart
        for (int i = 0; i < 6; i++) {
            float a = i * (float) (Math.PI / 3.0) + t * 0.3f;
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(2.15f * pulse, 0, 0);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(18f * (float) Math.sin(t * 2.0f + i)));
            drawTranslucentBox(m, vc, 0.28f, 2.1f, 0.42f, 0.16f, 0.09f, 0.12f, 0.82f);
            // Molten lava vein inside each rib
            m.translate(-0.18, 0, 0);
            drawTranslucentBox(m, vc, 0.12f, 1.75f, 0.16f, 1.0f, 0.45f, 0.10f, 0.75f);
            m.pop();
        }
        // Erupting magma plumes shooting upward & outward
        for (int p = 0; p < 8; p++) {
            float a = p * (float) (Math.PI * 0.25) - t * 1.1f;
            float rise = ((t * 1.8f + p * 0.4f) % 1.0f);
            float r = 0.8f + rise * 2.6f;
            float y = -0.5f + (float) Math.sin(rise * Math.PI) * 3.4f;
            m.push();
            m.translate(Math.cos(a) * r, y, Math.sin(a) * r);
            drawTranslucentCube(m, vc, 0.24f * (1.2f - rise), 1.0f, 0.55f, 0.12f, 0.78f);
            m.pop();
        }
        m.pop();
    }

    // 3. CRIMSON SANCTUM — Blooming 8-Petal Scarlet Lotus Shrine
    private static void renderCrimsonSanctum(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        float bloom = 32f + (float) Math.sin(t * 1.4f) * 14f;
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.4f));
        // Levitating golden-rose crystal stamen at center
        m.push();
        m.translate(0, 0.6 + Math.sin(t * 2.5f) * 0.25, 0);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(-t * 1.6f));
        drawTranslucentBox(m, vc, 0.45f * pulse, 1.55f * pulse, 0.45f * pulse, 1.0f, 0.85f, 0.55f, 0.86f);
        m.pop();
        // Outer tier: 8 wide translucent crimson lotus petals opening & breathing
        for (int i = 0; i < 8; i++) {
            float a = i * (float) (Math.PI * 0.25);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(1.35, -0.4, 0);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-bloom));
            drawTranslucentBox(m, vc, 0.14f, 1.95f, 0.78f, 1.0f, 0.16f, 0.42f, 0.62f);
            m.translate(0, 1.1, 0);
            drawTranslucentBox(m, vc, 0.10f, 0.95f, 0.48f, 1.0f, 0.65f, 0.80f, 0.72f);
            m.pop();
        }
        // Inner tier: 8 steeper rose petals offset by 22.5 deg
        for (int i = 0; i < 8; i++) {
            float a = i * (float) (Math.PI * 0.25) + (float) (Math.PI / 8.0);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(0.85, -0.1, 0);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-(bloom * 0.55f)));
            drawTranslucentBox(m, vc, 0.12f, 1.45f, 0.52f, 1.0f, 0.40f, 0.65f, 0.70f);
            m.pop();
        }
        m.pop();
    }

    // 4. IVORY ASCENSION — Seraphic 6-Winged Angelic Gate & Triple Golden Halo
    private static void renderIvoryAscension(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        float flap = (float) Math.sin(t * 2.4f) * 20f;
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.32f));
        // Towering alabaster ascension arch gate (2 pillars + lintel)
        m.push(); m.translate(-1.35, 0.2, 0); drawTranslucentBox(m, vc, 0.28f, 2.85f, 0.28f, 0.98f, 0.96f, 0.88f, 0.78f); m.pop();
        m.push(); m.translate(1.35, 0.2, 0);  drawTranslucentBox(m, vc, 0.28f, 2.85f, 0.28f, 0.98f, 0.96f, 0.88f, 0.78f); m.pop();
        m.push(); m.translate(0, 3.05, 0);    drawTranslucentBox(m, vc, 1.85f, 0.30f, 0.36f, 1.0f, 0.92f, 0.55f, 0.85f); m.pop();
        // Radiant ivory portal beam inside gate
        drawTranslucentBox(m, vc, 0.95f, 2.55f, 0.08f, 1.0f, 1.0f, 0.94f, 0.34f);
        // 3 pairs of flapping seraphic wings (6 wings!)
        for (int tier = 0; tier < 3; tier++) {
            float yOff = -0.8f + tier * 1.15f;
            float span = 2.6f - tier * 0.35f;
            for (int side : new int[]{-1, 1}) {
                m.push();
                m.translate(side * 1.45, yOff, 0);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (18f + flap)));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (-15f + tier * 12f)));
                drawTranslucentBox(m, vc, span * 0.5f, 0.38f, 0.10f, 1.0f, 0.98f, 0.90f, 0.72f);
                m.translate(side * span * 0.45, 0.18, 0);
                drawTranslucentBox(m, vc, span * 0.35f, 0.22f, 0.08f, 1.0f, 0.90f, 0.48f, 0.65f);
                m.pop();
            }
        }
        m.pop();
        // Triple radiant golden halo crowning the top
        m.push(); m.translate(0, 3.4, 0);
        drawOrbitalRing(m, vc, t * 1.2f, 0f, 1.65f * pulse, 0.12f, 1.0f, 0.92f, 0.45f, 0.72f);
        drawOrbitalRing(m, vc, -t * 0.9f, 18f, 2.15f, 0.09f, 1.0f, 1.0f, 0.92f, 0.55f);
        m.pop();
    }

    // 5. TECTONIC CORE — 6 Grinding Planetary Crust Slabs & Incandescent Dynamo
    private static void renderTectonicCore(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        // Blazing incandescent white-orange dynamo sphere core
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 1.4f));
        m.multiply(RotationAxis.POSITIVE_X.rotation(t * 0.9f));
        drawTranslucentCube(m, vc, 1.05f * pulse, 1.0f, 0.55f, 0.14f, 0.85f);
        drawTranslucentCube(m, vc, 0.65f, 1.0f, 0.95f, 0.75f, 0.92f);
        m.pop();
        // 6 massive planetary crust slabs shifting & grinding on 3D axes
        float[][] axes = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        for (int i = 0; i < 6; i++) {
            float shift = 2.05f + (float) Math.sin(t * 2.2f + i * 1.1f) * 0.55f;
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.35f));
            m.translate(axes[i][0] * shift, axes[i][1] * shift, axes[i][2] * shift);
            float hx = axes[i][0] != 0 ? 0.32f : 1.35f;
            float hy = axes[i][1] != 0 ? 0.32f : 1.35f;
            float hz = axes[i][2] != 0 ? 0.32f : 1.35f;
            drawTranslucentBox(m, vc, hx, hy, hz, 0.24f, 0.15f, 0.12f, 0.78f);
            // Glowing magma rim on each tectonic slab
            drawTranslucentBox(m, vc, hx * 0.75f, hy * 0.75f, hz * 0.75f, 1.0f, 0.48f, 0.15f, 0.55f);
            m.pop();
        }
        m.pop();
    }

    // 6. SOLAR CRUCIBLE — Alchemical Golden Furnace Chalice, 3 Gyro Rings & Twin Plasma Jets
    private static void renderSolarCrucible(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        // Blazing twin vertical solar jets (8 blocks tall!)
        drawTranslucentBox(m, vc, 0.38f * pulse, 3.85f, 0.38f * pulse, 1.0f, 0.72f, 0.15f, 0.52f);
        drawTranslucentBox(m, vc, 0.18f, 4.15f, 0.18f, 1.0f, 0.98f, 0.80f, 0.82f);
        // Floating golden furnace bowl (octagon of angled chalice plates)
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.6f));
        for (int i = 0; i < 8; i++) {
            float a = i * (float) (Math.PI * 0.25);
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(1.55, -0.4, 0);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-25f));
            drawTranslucentBox(m, vc, 0.18f, 1.35f, 0.65f, 0.95f, 0.68f, 0.15f, 0.72f);
            m.pop();
        }
        m.pop();
        m.pop();
        // 3 nested counter-rotating gyroscopic flame rings
        drawOrbitalRing(m, vc, t * 1.5f, 25f, 2.35f * pulse, 0.16f, 1.0f, 0.78f, 0.22f, 0.65f);
        drawOrbitalRing(m, vc, -t * 1.8f, -55f, 2.85f, 0.14f, 1.0f, 0.45f, 0.10f, 0.58f);
        drawOrbitalRing(m, vc, t * 2.1f, 80f, 3.25f, 0.10f, 1.0f, 0.95f, 0.60f, 0.52f);
    }

    // 7. CORE CATACLYSM — Jagged Crimson-Black Reality Rift & 8 Imploding Fracture Monoliths
    private static void renderCoreCataclysm(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        float implode = 1.0f - (float) Math.abs(Math.sin(t * 2.6f)) * 0.45f;
        m.push();
        m.translate(0.5, 0.5, 0.5);
        // Pitch-black jagged dimensional rift slash at center
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.5f));
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(18f));
        drawTranslucentBox(m, vc, 0.35f, 3.2f * pulse, 0.16f, 0.05f, 0.01f, 0.04f, 0.94f);
        drawTranslucentBox(m, vc, 0.62f * pulse, 3.45f, 0.08f, 1.0f, 0.12f, 0.28f, 0.55f);
        m.pop();
        // 8 huge fractured crimson monolith shards slamming inward & rebounding
        for (int i = 0; i < 8; i++) {
            float a = i * (float) (Math.PI * 0.25) + t * 0.65f;
            float elev = ((i % 2 == 0) ? 1.15f : -1.15f) * implode;
            float rad = (1.85f + 1.45f * implode);
            m.push();
            m.translate(Math.cos(a) * rad, elev, Math.sin(a) * rad);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(-a));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i % 2 == 0 ? 45f : -45f));
            drawTranslucentBox(m, vc, 0.95f, 0.28f, 0.28f, 1.0f, 0.18f, 0.32f, 0.78f);
            drawTranslucentBox(m, vc, 0.55f, 0.14f, 0.14f, 1.0f, 0.85f, 0.90f, 0.88f);
            m.pop();
        }
        m.pop();
    }

    // 8. HYPERION ECLIPSE (OTHERWORLDLY ~15x15!) — Colossal Pitch-Black Eclipse Disc & 12-Ray Solar Corona
    private static void renderHyperionEclipse(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.30f));
        // Massive pitch-black eclipse void core
        drawTranslucentCube(m, vc, 1.35f, 0.03f, 0.01f, 0.02f, 0.96f);
        // Blazing golden-orange corona halo frame
        drawTranslucentBox(m, vc, 1.68f * pulse, 1.68f * pulse, 0.25f, 1.0f, 0.55f, 0.10f, 0.58f);
        // 12 sweeping solar flare corona rays radiating out like a blazing eclipse!
        for (int i = 0; i < 12; i++) {
            float a = i * (float) (Math.PI / 6.0) + t * 0.45f;
            float rayLen = (i % 2 == 0 ? 2.85f : 2.05f) * pulse;
            m.push();
            m.multiply(RotationAxis.POSITIVE_Z.rotation(a));
            m.translate(1.55 + rayLen * 0.45, 0, 0);
            drawTranslucentBox(m, vc, rayLen * 0.5f, 0.18f, 0.16f, 1.0f, 0.72f, 0.18f, 0.74f);
            drawTranslucentBox(m, vc, rayLen * 0.32f, 0.08f, 0.22f, 1.0f, 0.98f, 0.75f, 0.85f);
            m.pop();
        }
        // Twin counter-orbiting eclipse moons
        for (int k = 0; k < 2; k++) {
            float ang = t * 1.1f + k * (float) Math.PI;
            m.push();
            m.translate(Math.cos(ang) * 3.35, Math.sin(ang * 2.0f) * 0.65, Math.sin(ang) * 3.35);
            drawTranslucentCube(m, vc, 0.48f, 0.06f, 0.03f, 0.05f, 0.92f);
            drawTranslucentCube(m, vc, 0.64f * pulse, 1.0f, 0.65f, 0.15f, 0.42f);
            m.pop();
        }
        m.pop();
        drawOrbitalRing(m, vc, t * 0.8f, 15f, 3.1f * pulse, 0.22f, 1.0f, 0.55f, 0.12f, 0.65f);
        drawOrbitalRing(m, vc, -t * 1.2f, -70f, 3.65f, 0.16f, 1.0f, 0.90f, 0.40f, 0.52f);
    }

    // 9. SOLARIS IMPERIUM (OTHERWORLDLY ~15x15!) — Monumental 8-Spire Imperial Golden Sun-Crown Cathedral
    private static void renderSolarisImperium(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.35f));
        // Radiating golden astrolabe sun-dial floor disc
        drawTranslucentBox(m, vc, 3.4f * pulse, 0.10f, 3.4f * pulse, 1.0f, 0.88f, 0.28f, 0.32f);
        // Blazing imperial sun throne crystal core
        m.push();
        m.translate(0, 0.4 + Math.sin(t * 1.8f) * 0.22, 0);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(-t * 1.2f));
        drawTranslucentBox(m, vc, 0.85f * pulse, 1.75f * pulse, 0.85f * pulse, 1.0f, 0.96f, 0.55f, 0.85f);
        drawTranslucentCube(m, vc, 1.25f, 1.0f, 0.82f, 0.15f, 0.36f);
        m.pop();
        // 8 towering Imperial Crown Spires forming a colossal golden crown!
        for (int i = 0; i < 8; i++) {
            float a = i * (float) (Math.PI * 0.25);
            float h = (i % 2 == 0) ? 2.65f : 1.85f;
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.translate(2.45, h * 0.35f, 0);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-14f));
            drawTranslucentBox(m, vc, 0.22f, h, 0.34f, 1.0f, 0.86f, 0.22f, 0.78f);
            // Floating crown jewel above each spire tip
            m.translate(0, h + 0.45, 0);
            drawTranslucentCube(m, vc, 0.28f * pulse, 1.0f, 1.0f, 0.92f, 0.90f);
            m.pop();
        }
        m.pop();
        // Giant celestial crown halo + orbiting solar sceptres
        m.push(); m.translate(0, 2.2, 0);
        drawOrbitalRing(m, vc, t * 0.9f, 0f, 2.85f * pulse, 0.20f, 1.0f, 0.92f, 0.35f, 0.72f);
        m.pop();
        drawOrbitingShards(m, vc, -t * 1.1f, 8, 3.45f, 0.9f, 0.20f, 0.85f, 1.0f, 0.96f, 0.62f, 0.75f);
    }

    // 10. AMETHYST SANCTUM (Geode Cave — Unfathomable) — 4 Arched Geode Cathedral Ribs & Resonant Crystal Choir
    private static void renderAmethystSanctum(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.4f));
        // Split-geode resonant crystal choir hovering in center (3 harmonic tuning forks)
        for (int k = -1; k <= 1; k++) {
            float vib = (float) Math.sin(t * 5.0f + k * 2.0f) * 0.14f;
            m.push();
            m.translate(k * 0.68, vib, 0);
            drawTranslucentBox(m, vc, 0.20f, 1.85f - Math.abs(k) * 0.4f, 0.20f, 0.88f, 0.45f, 1.0f, 0.84f);
            m.pop();
        }
        // 4 curved gothic amethyst cathedral arches
        for (int i = 0; i < 4; i++) {
            float a = i * (float) (Math.PI * 0.5);
            for (int seg = 0; seg < 6; seg++) {
                float frac = seg / 5.0f;
                float r = 2.4f - frac * 1.9f;
                float y = -1.6f + (float) Math.sin(frac * Math.PI * 0.55) * 4.4f;
                m.push();
                m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
                m.translate(r, y, 0);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(frac * 65f));
                drawTranslucentBox(m, vc, 0.24f, 0.55f, 0.34f, 0.68f, 0.24f, 0.95f, 0.72f);
                m.pop();
            }
        }
        m.pop();
        drawOrbitalRing(m, vc, t * 1.3f, 0f, 2.35f * pulse, 0.12f, 0.92f, 0.55f, 1.0f, 0.58f);
    }

    // 11. PRISM SINGULARITY (Prismatic Cave — Unfathomable) — Giant Rotating Rainbow Prism & 6 Spectrum Lasers
    private static void renderPrismSingularity(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        float[][] spectrum = {
                {1.0f, 0.18f, 0.22f}, {1.0f, 0.58f, 0.12f}, {1.0f, 0.96f, 0.20f},
                {0.20f, 1.0f, 0.45f}, {0.18f, 0.90f, 1.0f}, {0.75f, 0.28f, 1.0f}
        };
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.7f));
        m.multiply(RotationAxis.POSITIVE_X.rotation(t * 0.25f));
        // Pure crystal white-glass prism core
        drawTranslucentBox(m, vc, 1.05f * pulse, 1.65f * pulse, 1.05f * pulse, 0.95f, 0.98f, 1.0f, 0.62f);
        drawTranslucentCube(m, vc, 0.55f, 1.0f, 1.0f, 1.0f, 0.90f);
        // 6 full-spectrum rainbow laser beams refracting outward in a 3D fan!
        for (int i = 0; i < 6; i++) {
            float a = i * (float) (Math.PI / 3.0);
            float tilt = -25f + i * 10f;
            float[] c = spectrum[i];
            m.push();
            m.multiply(RotationAxis.POSITIVE_Y.rotation(a));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(tilt));
            m.translate(2.35, 0, 0);
            drawTranslucentBox(m, vc, 2.15f * pulse, 0.14f, 0.14f, c[0], c[1], c[2], 0.80f);
            drawTranslucentBox(m, vc, 2.15f * pulse, 0.28f, 0.28f, c[0], c[1], c[2], 0.28f);
            m.pop();
        }
        m.pop();
    }

    // 12. AURELIAN VAULT (Gilded Cave — Unfathomable) — Unsealing 6-Door Golden Reliquary Cube & Orbiting Keys
    private static void renderAurelianVault(MatrixStack m, VertexConsumer vc, float t, float pulse) {
        float open = 1.45f + (float) Math.sin(t * 1.6f) * 0.55f;
        m.push();
        m.translate(0.5, 0.5, 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotation(t * 0.45f));
        // Blinding sun-gold inner treasure relic core
        m.push();
        m.multiply(RotationAxis.POSITIVE_X.rotation(t * 1.2f));
        m.multiply(RotationAxis.POSITIVE_Z.rotation(t * 0.9f));
        drawTranslucentCube(m, vc, 0.82f * pulse, 1.0f, 0.96f, 0.62f, 0.92f);
        m.pop();
        // 6 ornate golden vault doors breathing open & closed around the relic!
        float[][] dirs = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        for (float[] d : dirs) {
            m.push();
            m.translate(d[0] * open, d[1] * open, d[2] * open);
            float hx = d[0] != 0 ? 0.18f : 1.15f;
            float hy = d[1] != 0 ? 0.18f : 1.15f;
            float hz = d[2] != 0 ? 0.18f : 1.15f;
            drawTranslucentBox(m, vc, hx, hy, hz, 0.96f, 0.74f, 0.16f, 0.74f);
            drawTranslucentBox(m, vc, hx * 0.5f, hy * 0.5f, hz * 0.5f, 1.0f, 0.95f, 0.60f, 0.65f);
            m.pop();
        }
        // 4 ornate golden treasury keys orbiting outside the vault
        for (int k = 0; k < 4; k++) {
            float a = k * (float) (Math.PI * 0.5) - t * 1.0f;
            m.push();
            m.translate(Math.cos(a) * 2.95, Math.sin(t * 2.0f + k) * 0.45, Math.sin(a) * 2.95);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(-a));
            drawTranslucentBox(m, vc, 0.12f, 0.85f, 0.12f, 1.0f, 0.86f, 0.25f, 0.86f);
            m.translate(0, 0.85, 0);
            drawTranslucentBox(m, vc, 0.34f, 0.34f, 0.10f, 1.0f, 0.96f, 0.65f, 0.88f);
            m.pop();
        }
        m.pop();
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
