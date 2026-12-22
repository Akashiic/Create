package com.akashic.modern.client.gui.screens.inventory;

import java.nio.FloatBuffer;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.akashic.modern.blaze3d.platform.Lighting;
import com.akashic.modern.client.gui.GuiFrame;
import com.akashic.modern.client.gui.GuiGraphics;

/** O desenho de uma criatura numa tela, como a do jogador no inventário. */
public final class InventoryScreen {

    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private InventoryScreen() {}

    /** Desenha no meio do retângulo dado, olhando para o mouse. */
    public static void renderEntityInInventoryFollowsMouse(GuiGraphics graphics, int x1, int y1, int x2, int y2,
        int scale, float yOffset, float mouseX, float mouseY, EntityLivingBase entity) {
        float x = (x1 + x2) / 2F;
        float y = (y1 + y2) / 2F;
        float turn = (float) Math.atan((x - mouseX) / 40);
        float tilt = (float) Math.atan((y - mouseY) / 40) * 20;

        float body = entity.renderYawOffset, yaw = entity.rotationYaw, pitch = entity.rotationPitch;
        float head = entity.rotationYawHead, headBefore = entity.prevRotationYawHead;
        entity.renderYawOffset = 180 + turn * 20;
        entity.rotationYaw = 180 + turn * 40;
        entity.rotationPitch = -tilt;
        entity.rotationYawHead = entity.rotationYaw;
        entity.prevRotationYawHead = entity.rotationYaw;
        graphics.enableScissor(x1, y1, x2, y2);
        try {
            render(graphics, x, y, scale, entity.height / 2 + yOffset, tilt, entity);
        } finally {
            graphics.disableScissor();
            entity.renderYawOffset = body;
            entity.rotationYaw = yaw;
            entity.rotationPitch = pitch;
            entity.rotationYawHead = head;
            entity.prevRotationYawHead = headBefore;
        }
    }

    private static void render(GuiGraphics graphics, float x, float y, float scale, float lift, float tilt,
        EntityLivingBase entity) {
        graphics.flush();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LIGHTING_BIT);
        GL11.glPushMatrix();
        MATRIX.clear();
        graphics.pose()
            .last()
            .pose()
            .get(MATRIX);
        GL11.glMultMatrix(MATRIX);

        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_COLOR_MATERIAL);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        RenderHelper.enableStandardItemLighting();
        Lighting.setupForEntityInInventory();

        GL11.glTranslatef(x, y, 50);
        GL11.glScalef(scale, scale, -scale);
        GL11.glTranslatef(0, lift, 0);
        GL11.glRotatef(180, 0, 0, 1);
        GL11.glRotatef(tilt, 1, 0, 0);
        // No 1.7.10 a posição do jogador fica nos olhos.
        GL11.glTranslatef(0, entity.yOffset, 0);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);

        RenderManager manager = RenderManager.instance;
        float view = manager.playerViewY;
        manager.playerViewY = 180;
        manager.renderEntityWithPosYaw(entity, 0, 0, 0, 0, 1);
        manager.playerViewY = view;

        // O desenho de criaturas do 1.7.10 deixa ligada a textura de luz.
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
        GuiFrame.resetState();
    }
}
