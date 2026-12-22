package com.akashic.modern.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.systems.RenderSystem;

/** O panorama do menu: um cubo com uma foto em cada face, visto de dentro. */
public class CubeMap {

    private static final int FACES = 6;
    /** Quantas vezes o cubo é desenhado, com desvios menores que um pixel, para suavizar. */
    private static final int SAMPLES_PER_AXIS = 2;
    /** Os cantos de cada face, na ordem das fotos: frente, direita, trás, esquerda, cima e baixo. */
    private static final int[][][] CORNERS = { { { -1, -1, 1 }, { -1, 1, 1 }, { 1, 1, 1 }, { 1, -1, 1 } },
        { { 1, -1, 1 }, { 1, 1, 1 }, { 1, 1, -1 }, { 1, -1, -1 } },
        { { 1, -1, -1 }, { 1, 1, -1 }, { -1, 1, -1 }, { -1, -1, -1 } },
        { { -1, -1, -1 }, { -1, 1, -1 }, { -1, 1, 1 }, { -1, -1, 1 } },
        { { -1, -1, -1 }, { -1, -1, 1 }, { 1, -1, 1 }, { 1, -1, -1 } },
        { { -1, 1, 1 }, { -1, 1, -1 }, { 1, 1, -1 }, { 1, 1, 1 } } };

    private final ResourceLocation[] images = new ResourceLocation[FACES];

    /** @param base caminho das fotos, sem o {@code _0.png} do fim */
    public CubeMap(ResourceLocation base) {
        for (int i = 0; i < FACES; i++)
            images[i] = new ResourceLocation(base.getResourceDomain(), base.getResourcePath() + "_" + i + ".png");
    }

    /** @param pitch inclinação e @param yaw giro, em graus */
    public void render(Minecraft minecraft, float pitch, float yaw, float alpha) {
        RenderSystem.backupProjectionMatrix();
        float aspect = (float) minecraft.displayWidth / minecraft.displayHeight;
        RenderSystem.setProjectionMatrix(
            new Matrix4f().setPerspective((float) Math.toRadians(85), aspect, 0.05F, 10),
            null);
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glLoadIdentity();
        GL11.glRotatef(180, 1, 0, 0);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);

        int samples = SAMPLES_PER_AXIS * SAMPLES_PER_AXIS;
        for (int i = 0; i < samples; i++) {
            GL11.glPushMatrix();
            float dx = ((float) (i % SAMPLES_PER_AXIS) / SAMPLES_PER_AXIS - 0.5F) / 256;
            float dy = ((float) (i / SAMPLES_PER_AXIS) / SAMPLES_PER_AXIS - 0.5F) / 256;
            GL11.glTranslatef(dx, dy, 0);
            GL11.glRotatef(pitch, 1, 0, 0);
            GL11.glRotatef(yaw, 0, 1, 0);
            // Cada camada cobre a média das anteriores.
            GL11.glColor4f(1, 1, 1, (float) Math.round(255 * alpha) / (i + 1) / 255);
            for (int face = 0; face < FACES; face++) renderFace(minecraft, face);
            GL11.glPopMatrix();
        }

        GL11.glDepthMask(true);
        GL11.glPopAttrib();
        GL11.glPopMatrix();
        GL11.glColor4f(1, 1, 1, 1);
        RenderSystem.restoreProjectionMatrix();
    }

    private void renderFace(Minecraft minecraft, int face) {
        minecraft.getTextureManager()
            .bindTexture(images[face]);
        GL11.glBegin(GL11.GL_QUADS);
        for (int i = 0; i < 4; i++) {
            int[] corner = CORNERS[face][i];
            GL11.glTexCoord2f(i / 2, (i + 1) / 2 % 2);
            GL11.glVertex3f(corner[0], corner[1], corner[2]);
        }
        GL11.glEnd();
    }
}
