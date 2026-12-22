package com.akashic.modern.blaze3d.vertex;

import java.nio.ByteBuffer;

import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.systems.RenderSystem;

/** Desenha um {@link MeshData} com o estado atual, pelo {@link Tessellator} do 1.7.10. */
public final class BufferUploader {

    private BufferUploader() {}

    public static void drawWithShader(MeshData mesh) {
        draw(mesh);
    }

    public static void draw(MeshData mesh) {
        VertexFormat format = mesh.drawState()
            .format();
        ByteBuffer data = mesh.vertexBuffer();
        int stride = format.getVertexSize();
        int texture = format.color ? 16 : 12;
        int light = texture + (format.texture ? 8 : 0) + (format.overlay ? 4 : 0);

        // No jogo moderno quem decide se há textura é o formato, não um estado à parte.
        boolean textured = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        if (textured != format.texture) toggle(GL11.GL_TEXTURE_2D, format.texture);
        RenderSystem.bindShaderTexture(format.texture);
        boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        if (lighting && !format.normal) GL11.glDisable(GL11.GL_LIGHTING);
        boolean smooth = GL11.glGetInteger(GL11.GL_SHADE_MODEL) == GL11.GL_SMOOTH;
        if (!smooth) GL11.glShadeModel(GL11.GL_SMOOTH);

        float[] tint = RenderSystem.getShaderColor();
        Tessellator t = Tessellator.instance;
        t.startDrawing(mesh.drawState()
            .mode().asGLMode);
        for (int i = 0; i < mesh.drawState()
            .vertexCount(); i++) {
            int o = i * stride;
            int c = format.color ? data.getInt(o + 12) : -1;
            t.setColorRGBA(
                (int) ((c & 255) * tint[0]),
                (int) ((c >> 8 & 255) * tint[1]),
                (int) ((c >> 16 & 255) * tint[2]),
                (int) ((c >>> 24) * tint[3]));
            if (format.light) t.setBrightness(data.getInt(o + light));
            if (format.normal) {
                int n = data.getInt(o + stride - 4);
                t.setNormal((byte) n / 127F, (byte) (n >> 8) / 127F, (byte) (n >> 16) / 127F);
            }
            float x = data.getFloat(o), y = data.getFloat(o + 4), z = data.getFloat(o + 8);
            if (format.texture) t.addVertexWithUV(x, y, z, data.getFloat(o + texture), data.getFloat(o + texture + 4));
            else t.addVertex(x, y, z);
        }
        t.draw();

        if (!smooth) GL11.glShadeModel(GL11.GL_FLAT);
        if (lighting && !format.normal) GL11.glEnable(GL11.GL_LIGHTING);
        if (textured != format.texture) toggle(GL11.GL_TEXTURE_2D, textured);
        mesh.close();
    }

    private static void toggle(int capability, boolean on) {
        if (on) GL11.glEnable(capability);
        else GL11.glDisable(capability);
    }
}
