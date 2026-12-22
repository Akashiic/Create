package com.akashic.modern.client.gui;

import java.nio.FloatBuffer;
import java.util.ArrayDeque;
import java.util.Deque;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.akashic.modern.blaze3d.platform.Lighting;
import com.akashic.modern.blaze3d.platform.Window;
import com.akashic.modern.blaze3d.systems.RenderSystem;

/**
 * Trecho desenhado com as regras do jogo moderno dentro do 1.7.10. Troca a projeção, que lá é bem mais funda, e devolve
 * tudo no fim.
 */
public final class GuiFrame {

    /** Profundidade que cabe para cada lado do zero. O 1.7.10 só tem mil. */
    private static final float DEPTH = 10000;
    private static final float NEAR = 1000;

    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);
    private static final Deque<Matrix4f> PROJECTIONS = new ArrayDeque<>();
    private static GuiGraphics graphics;

    private GuiFrame() {}

    public static GuiGraphics begin() {
        if (graphics == null) graphics = new GuiGraphics(Minecraft.getMinecraft());

        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LIGHTING_BIT
                | GL11.GL_CURRENT_BIT | GL11.GL_SCISSOR_BIT);
        clearDepth();
        MATRIX.clear();
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, MATRIX);
        PROJECTIONS.push(new Matrix4f().set(MATRIX));

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glLoadIdentity();
        double scale = Window.INSTANCE.getGuiScale();
        GL11.glOrtho(
            0,
            Window.INSTANCE.getWidth() / scale,
            Window.INSTANCE.getHeight() / scale,
            0,
            NEAR,
            NEAR + 2 * DEPTH);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glTranslatef(0, 0, -NEAR - DEPTH);

        resetState();
        Lighting.setupFor3DItems();
        return graphics;
    }

    /** O estado com que as telas do jogo moderno contam. Para depois de deixar o 1.7.10 desenhar. */
    public static void resetState() {
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_CULL_FACE);
        // O jogo moderno só descarta o que é totalmente transparente.
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    /** A profundidade do 1.7.10 está em outra escala, e as duas não se misturam. */
    private static void clearDepth() {
        if (!PROJECTIONS.isEmpty()) return;
        GL11.glDepthMask(true);
        GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
    }

    public static void end() {
        graphics.flush();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        MATRIX.clear();
        PROJECTIONS.pop()
            .get(MATRIX);
        GL11.glLoadMatrix(MATRIX);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        clearDepth();
        GL11.glPopAttrib();
    }
}
