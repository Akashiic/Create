package com.akashic.modern.neoforge.internal;

import java.nio.FloatBuffer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.EntityLivingBase;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.akashic.modern.client.Camera;
import com.akashic.modern.client.renderer.GameRenderer;
import com.akashic.modern.neoforge.client.event.ViewportEvent;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.util.Mth;

/** O que o port muda na câmera: para onde ela aponta e a altura dos olhos de quem mudou de tamanho. */
public final class ClientCamera {

    /** O 1.7.10 põe a câmera em primeira pessoa este tanto atrás dos olhos. */
    private static final float BEHIND_EYES = 0.1F;

    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);
    private static float eyeOffset;
    private static float oldEyeOffset;

    private ClientCamera() {}

    static void tick() {
        float wanted = Minecraft.getMinecraft().renderViewEntity instanceof PlayerEyes eyes ? eyes.port$eyeOffset() : 0;
        oldEyeOffset = eyeOffset;
        eyeOffset += (wanted - eyeOffset) * 0.5F;
    }

    /** Quanto somar à altura comum dos olhos, com a passagem de uma altura à outra suavizada. */
    public static float eyeOffset(float partialTick) {
        return Mth.lerp(partialTick, oldEyeOffset, eyeOffset);
    }

    /** Chamado antes de o jogo posicionar a câmera: gira o que ele vai fazer se um ouvinte pedir outra direção. */
    public static void turn(float partialTick) {
        Minecraft mc = Minecraft.getMinecraft();
        GameSettings settings = mc.gameSettings;
        EntityLivingBase view = mc.renderViewEntity;
        // Na cama e na câmera de depuração quem manda na direção é o jogo.
        if (view.isPlayerSleeping() || settings.debugCamEnable) return;
        float yaw = view.prevRotationYaw + (view.rotationYaw - view.prevRotationYaw) * partialTick;
        float pitch = view.prevRotationPitch + (view.rotationPitch - view.prevRotationPitch) * partialTick;
        if (settings.thirdPersonView == 2) {
            yaw += 180;
            pitch = -pitch;
        }
        ViewportEvent.ComputeCameraAngles event = NeoForge.EVENT_BUS.post(
            new ViewportEvent.ComputeCameraAngles(
                GameRenderer.INSTANCE,
                Camera.main(),
                partialTick,
                yaw,
                pitch,
                0));
        if (event.getYaw() == yaw && event.getPitch() == pitch && event.getRoll() == 0) return;
        // A posição não muda, então basta desfazer a direção do jogo e pôr a outra no lugar.
        float behind = settings.thirdPersonView == 0 ? BEHIND_EYES : 0;
        Matrix4f turn = new Matrix4f().translate(0, 0, -behind)
            .rotateZ(event.getRoll() * Mth.DEG_TO_RAD)
            .rotateX(event.getPitch() * Mth.DEG_TO_RAD)
            .rotateY((event.getYaw() - yaw) * Mth.DEG_TO_RAD)
            .rotateX(-pitch * Mth.DEG_TO_RAD)
            .translate(0, 0, behind);
        MATRIX.clear();
        turn.get(MATRIX);
        GL11.glMultMatrix(MATRIX);
    }
}
