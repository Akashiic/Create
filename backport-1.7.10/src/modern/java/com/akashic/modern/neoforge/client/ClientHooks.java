package com.akashic.modern.neoforge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.neoforge.client.event.InputEvent;
import com.akashic.modern.neoforge.client.event.RenderArmEvent;
import com.akashic.modern.neoforge.client.event.RenderHandEvent;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.entity.HumanoidArm;
import com.akashic.modern.world.item.ItemDisplayContext;

/** Perguntas que o jogo moderno faz aos mods no cliente. */
public final class ClientHooks {

    private ClientHooks() {}

    /** @param button 0 para atacar, 1 para usar, 2 para escolher o bloco */
    public static InputEvent.InteractionKeyMappingTriggered onClickInput(int button, KeyBinding key,
        InteractionHand hand) {
        return NeoForge.EVENT_BUS.post(new InputEvent.InteractionKeyMappingTriggered(button, key, hand));
    }

    /** Clique direito em nada e sem nada na mão. */
    public static void onEmptyClick(EntityPlayer player, InteractionHand hand) {
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickEmpty(player, hand));
    }

    /** Clique esquerdo em nada. */
    public static void onEmptyLeftClick(EntityPlayer player) {
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickEmpty(player));
    }

    /**
     * Uma das mãos vai ser desenhada em primeira pessoa.
     *
     * @return se alguém já a desenhou
     */
    public static boolean renderSpecificFirstPersonHand(InteractionHand hand, PoseStack poseStack,
        MultiBufferSource buffer, int light, float partialTick, float pitch, float swing, float equip,
        ItemStack stack) {
        return NeoForge.EVENT_BUS
            .post(new RenderHandEvent(hand, poseStack, buffer, light, partialTick, pitch, swing, equip, stack))
            .isCanceled();
    }

    /**
     * O braço vai ser desenhado em primeira pessoa, com a matriz atual do OpenGL.
     *
     * @return se alguém já o desenhou
     */
    public static boolean renderSpecificFirstPersonArm(AbstractClientPlayer player, HumanoidArm arm) {
        // Quem chama pode estar no meio da entrega de outro lote de vértices, por isso este é separado.
        MultiBufferSource.BufferSource buffer = MultiBufferSource.immediate();
        int light = (int) OpenGlHelper.lastBrightnessY << 16 | (int) OpenGlHelper.lastBrightnessX;
        boolean drawn = NeoForge.EVENT_BUS.post(new RenderArmEvent(new PoseStack(), buffer, light, player, arm))
            .isCanceled();
        buffer.endBatch();
        return drawn;
    }

    /** Põe na matriz a pose que o modelo pede para este uso. */
    public static BakedModel handleCameraTransforms(PoseStack poseStack, BakedModel model, ItemDisplayContext context,
        boolean leftHand) {
        return model.applyTransform(context, poseStack, leftHand);
    }

    /** @return quanto do tique atual já passou, mesmo com o jogo pausado */
    public static float partialTick() {
        return Minecraft.getMinecraft()
            .getTimer()
            .getGameTimeDeltaPartialTick(true);
    }
}
