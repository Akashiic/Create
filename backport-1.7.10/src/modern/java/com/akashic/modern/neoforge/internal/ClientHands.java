package com.akashic.modern.neoforge.internal;

import java.nio.FloatBuffer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.item.ItemStack;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.LevelRenderer;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.client.ClientHooks;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.item.ItemStacks;

/** As mãos em primeira pessoa. O 1.7.10 só desenha uma; a segunda é o Backhand que desenha, com outro desenhista. */
public final class ClientHands {

    private static final MultiBufferSource.BufferSource BUFFER = MultiBufferSource.immediate();
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private ClientHands() {}

    /**
     * Pergunta aos ouvintes se eles desenham a mão.
     *
     * @param equip quanto a mão já subiu depois da troca de item, de 0 a 1
     * @return se alguém a desenhou, e o jogo deve pular a vez dele
     */
    public static boolean drawn(ItemRenderer renderer, ItemStack shown, float partialTick, float equip) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityClientPlayerMP player = mc.thePlayer;
        boolean main = renderer == mc.entityRenderer.itemRenderer;
        int light = LevelRenderer
            .getLightColor(mc.theWorld, BlockPos.containing(player.posX, player.posY, player.posZ));
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 0xFFFF, light >>> 16);
        ClientDrawing.save();
        try {
            if (!main) unmirror();
            boolean canceled = ClientHooks.renderSpecificFirstPersonHand(
                main ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND,
                new PoseStack(),
                BUFFER,
                light,
                partialTick,
                player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTick,
                player.getSwingProgress(partialTick),
                1 - equip,
                ItemStacks.wrap(shown));
            BUFFER.endBatch();
            return canceled;
        } finally {
            ClientDrawing.restore();
        }
    }

    /** O Backhand desenha a segunda mão como a principal em um espelho; os ouvintes do port contam com o espaço comum. */
    private static void unmirror() {
        MATRIX.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, MATRIX);
        if (new Matrix4f(MATRIX).determinant3x3() >= 0) return;
        GL11.glScalef(-1, 1, 1);
        GL11.glCullFace(GL11.GL_BACK);
    }
}
