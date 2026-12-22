package com.akashic.modern.client.renderer;

import java.nio.FloatBuffer;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.akashic.modern.blaze3d.platform.Lighting;

/** Prepara o OpenGL para um trecho desenhado do jeito do 1.7.10 e desfaz tudo depois. */
final class LegacyDraw {

    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private LegacyDraw() {}

    static void run(Matrix4f pose, int light, Runnable draw) {
        run(pose, light, RenderHelper::enableStandardItemLighting, draw);
    }

    /** Nas telas valem as luzes que o jogo moderno escolheu para elas. */
    static void runInGui(Matrix4f pose, int light, Runnable draw) {
        run(pose, light, () -> {
            RenderHelper.enableStandardItemLighting();
            Lighting.apply();
        }, draw);
    }

    private static void run(Matrix4f pose, int light, Runnable lighting, Runnable draw) {
        float oldX = OpenGlHelper.lastBrightnessX, oldY = OpenGlHelper.lastBrightnessY;
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        try {
            // Antes da matriz do desenho, para as luzes não girarem junto com ele.
            lighting.run();
            MATRIX.clear();
            pose.get(MATRIX);
            GL11.glMultMatrix(MATRIX);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 0xFFFF, light >>> 16);
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
            draw.run();
        } finally {
            GL11.glPopAttrib();
            GL11.glPopMatrix();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, oldX, oldY);
        }
    }
}
