package name.modid;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

/**
 * Custom Additive Neon Bloom RenderLayer (GL_SRC_ALPHA, GL_ONE) compatible with
 * Vanilla Fabric, Sodium, and Iris Shaders (Complementary / BSL bloom!).
 */
public class NeonRenderLayers extends RenderLayer {

    private static final Identifier BEAM_TEX = new Identifier("minecraft", "textures/entity/beacon_beam.png");

    public static final RenderLayer NEON_BLOOM = RenderLayer.of(
            "gregvregs_neon_bloom",
            VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL,
            VertexFormat.DrawMode.QUADS,
            256,
            false,
            true,
            MultiPhaseParameters.builder()
                    .program(BEACON_BEAM_PROGRAM)
                    .texture(new Texture(BEAM_TEX, false, false))
                    .transparency(ADDITIVE_TRANSPARENCY)
                    .cull(DISABLE_CULLING)
                    .writeMaskState(COLOR_MASK)
                    .lightmap(ENABLE_LIGHTMAP)
                    .overlay(ENABLE_OVERLAY_COLOR)
                    .build(false)
    );

    private NeonRenderLayers(String name, VertexFormat vertexFormat, VertexFormat.DrawMode drawMode,
                             int expectedBufferSize, boolean hasCrumbling, boolean translucent,
                             Runnable startAction, Runnable endAction) {
        super(name, vertexFormat, drawMode, expectedBufferSize, hasCrumbling, translucent, startAction, endAction);
    }
}
