package com.akashic.modern.client.gui.font.glyphs;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.gui.font.GlyphSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.ext.FontExt;

/** Uma letra pronta para virar vértices. */
public class BakedGlyph {

    private final Types types;
    private final float u0, v0, u1, v1;
    private final float width, up, down;

    public BakedGlyph(Types types, GlyphSource.Glyph glyph) {
        this(types, glyph.u0(), glyph.v0(), glyph.u1(), glyph.v1(), glyph.width(), glyph.top(), glyph.top() + glyph.height());
    }

    private BakedGlyph(Types types, float u0, float v0, float u1, float v1, float width, float up, float down) {
        this.types = types;
        this.u0 = u0;
        this.v0 = v0;
        this.u1 = u1;
        this.v1 = v1;
        this.width = width;
        this.up = up;
        this.down = down;
    }

    public static BakedGlyph white() {
        return new BakedGlyph(new Types(null), 0, 0, 1, 1, 0, 0, 0);
    }


    protected BakedGlyph() {
        this(new Types(null), 0, 0, 0, 0, 0, 0, 0);
    }

    public void render(boolean italic, float x, float y, Matrix4f pose, VertexConsumer buffer, float r, float g,
        float b, float a, int light) {
        float top = italic ? 1 - 0.25F * up : 0;
        float bottom = italic ? 1 - 0.25F * down : 0;
        vertex(buffer, pose, x + top, y + up, 0, r, g, b, a, u0, v0, light);
        vertex(buffer, pose, x + bottom, y + down, 0, r, g, b, a, u0, v1, light);
        vertex(buffer, pose, x + width + bottom, y + down, 0, r, g, b, a, u1, v1, light);
        vertex(buffer, pose, x + width + top, y + up, 0, r, g, b, a, u1, v0, light);
    }

    public void renderEffect(Effect e, Matrix4f pose, VertexConsumer buffer, int light) {
        vertex(buffer, pose, e.x0, e.y0, e.depth, e.r, e.g, e.b, e.a, u0, v0, light);
        vertex(buffer, pose, e.x1, e.y0, e.depth, e.r, e.g, e.b, e.a, u0, v1, light);
        vertex(buffer, pose, e.x1, e.y1, e.depth, e.r, e.g, e.b, e.a, u1, v1, light);
        vertex(buffer, pose, e.x0, e.y1, e.depth, e.r, e.g, e.b, e.a, u1, v0, light);
    }

    private static void vertex(VertexConsumer buffer, Matrix4f pose, float x, float y, float z, float r, float g,
        float b, float a, float u, float v, int light) {
        buffer.addVertex(pose, x, y, z)
            .setColor(r, g, b, a)
            .setUv(u, v)
            .setLight(light);
    }

    public RenderType renderType(FontExt.DisplayMode mode) {
        return switch (mode) {
            case NORMAL -> types.normal;
            case SEE_THROUGH -> types.seeThrough;
            case POLYGON_OFFSET -> types.polygonOffset;
        };
    }

    /** Retângulo liso. {@code y0} é a borda de baixo. */
    public record Effect(float x0, float y0, float x1, float y1, float depth, float r, float g, float b, float a) {}

    /** Os três jeitos de desenhar as letras de uma mesma textura. */
    public static final class Types {

        final RenderType normal;
        final RenderType seeThrough;
        final RenderType polygonOffset;

        /** @param bind liga a textura, ou {@code null} para cor lisa */
        public Types(Runnable bind) {
            normal = builder("text", bind).build();
            seeThrough = builder("text_see_through", bind).noDepthTest()
                .noDepthWrite()
                .build();
            polygonOffset = builder("text_polygon_offset", bind).polygonOffset()
                .build();
        }

        private static RenderType.Builder builder(String name, Runnable bind) {
            RenderType.Builder b = RenderType.builder(name)
                .translucent();
            return bind == null ? b.noTexture() : b.texture(bind)
                .cutout(0.1F);
        }
    }
}
