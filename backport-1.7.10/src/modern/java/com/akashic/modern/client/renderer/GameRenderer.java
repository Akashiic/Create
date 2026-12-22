package com.akashic.modern.client.renderer;

import java.nio.FloatBuffer;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.akashic.modern.client.Camera;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.phys.Vec3;

/** O que o código do port pede ao desenhista do jogo. */
public final class GameRenderer {

    public static final GameRenderer INSTANCE = new GameRenderer();

    private static final ShaderInstance POSITION = new ShaderInstance("position");
    private static final ShaderInstance POSITION_COLOR = new ShaderInstance("position_color");
    private static final ShaderInstance POSITION_TEX = new ShaderInstance("position_tex");
    private static final ShaderInstance POSITION_TEX_COLOR = new ShaderInstance("position_tex_color");
    private static final ShaderInstance PARTICLE = new ShaderInstance("particle");
    private static final ShaderInstance LINES = new ShaderInstance("rendertype_lines");

    public final ShaderInstance blitShader = new ShaderInstance("blit_screen");

    private final Camera mainCamera = new Camera();
    private final FloatBuffer buffer = BufferUtils.createFloatBuffer(16);
    private final Matrix4f beforeCamera = new Matrix4f();
    private final Matrix4f afterCamera = new Matrix4f();

    private GameRenderer() {}

    public Camera getMainCamera() {
        return mainCamera;
    }

    /** Chamado logo antes de o jogo posicionar a câmera. O que já está na matriz é o balanço de andar. */
    public void beforeCamera() {
        read(beforeCamera);
    }

    /** Chamado logo depois. A diferença entre as duas matrizes é a câmera, seja quem for que a tenha mudado. */
    public void afterCamera(float partialTicks) {
        EntityLivingBase entity = Minecraft.getMinecraft().renderViewEntity;
        if (entity == null) return;
        read(afterCamera);
        Vec3 origin = new Vec3(
            Mth.lerp(partialTicks, entity.lastTickPosX, entity.posX),
            Mth.lerp(partialTicks, entity.lastTickPosY, entity.posY),
            Mth.lerp(partialTicks, entity.lastTickPosZ, entity.posZ));
        mainCamera.setFromView(
            beforeCamera.invertAffine()
                .mul(afterCamera),
            origin,
            entity,
            Minecraft.getMinecraft().gameSettings.thirdPersonView != 0);
    }

    private void read(Matrix4f into) {
        buffer.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, buffer);
        into.set(buffer);
    }

    /** Campo de visão em graus, na vertical. */
    public double getFov(Camera camera, float partialTicks, boolean useSetting) {
        return Minecraft.getMinecraft().entityRenderer.modern$getFov(partialTicks, useSetting);
    }

    public LightTexture lightTexture() {
        return LightTexture.INSTANCE;
    }

    public static ShaderInstance getPositionShader() {
        return POSITION;
    }

    public static ShaderInstance getPositionColorShader() {
        return POSITION_COLOR;
    }

    public static ShaderInstance getPositionTexShader() {
        return POSITION_TEX;
    }

    public static ShaderInstance getPositionTexColorShader() {
        return POSITION_TEX_COLOR;
    }

    public static ShaderInstance getParticleShader() {
        return PARTICLE;
    }

    public static ShaderInstance getRendertypeLinesShader() {
        return LINES;
    }
}
