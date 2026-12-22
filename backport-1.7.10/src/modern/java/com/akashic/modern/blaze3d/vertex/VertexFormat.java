package com.akashic.modern.blaze3d.vertex;

import org.lwjgl.opengl.GL11;

/** Quais dados cada vértice leva, e quantos bytes ele ocupa em um {@link MeshData}. */
public final class VertexFormat {

    final boolean color;
    final boolean texture;
    final boolean overlay;
    final boolean light;
    final boolean normal;
    private final int size;

    VertexFormat(boolean color, boolean texture, boolean overlay, boolean light, boolean normal) {
        this.color = color;
        this.texture = texture;
        this.overlay = overlay;
        this.light = light;
        this.normal = normal;
        size = 12 + (color ? 4 : 0) + (texture ? 8 : 0) + (overlay ? 4 : 0) + (light ? 4 : 0) + (normal ? 4 : 0);
    }

    public int getVertexSize() {
        return size;
    }

    public enum Mode {

        LINES(GL11.GL_LINES),
        LINE_STRIP(GL11.GL_LINE_STRIP),
        DEBUG_LINES(GL11.GL_LINES),
        DEBUG_LINE_STRIP(GL11.GL_LINE_STRIP),
        TRIANGLES(GL11.GL_TRIANGLES),
        TRIANGLE_STRIP(GL11.GL_TRIANGLE_STRIP),
        TRIANGLE_FAN(GL11.GL_TRIANGLE_FAN),
        QUADS(GL11.GL_QUADS);

        public final int asGLMode;

        Mode(int asGLMode) {
            this.asGLMode = asGLMode;
        }
    }
}
