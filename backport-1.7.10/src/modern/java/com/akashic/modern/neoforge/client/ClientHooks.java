package com.akashic.modern.neoforge.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.neoforge.client.event.InputEvent;
import com.akashic.modern.neoforge.client.event.RenderArmEvent;
import com.akashic.modern.neoforge.client.event.RenderHandEvent;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent;
import com.akashic.modern.network.chat.FormattedText;
import com.akashic.modern.util.FormattedCharSequence;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.entity.HumanoidArm;
import com.akashic.modern.world.inventory.tooltip.TooltipComponent;
import com.akashic.modern.world.item.ItemDisplayContext;

/** Perguntas que o jogo moderno faz aos mods no cliente. */
public final class ClientHooks {

    private static final int MOUSE_GAP = 12;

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

    /** Monta a dica, quebrando as linhas que não caberiam na tela de nenhum dos lados do mouse. */
    public static List<ClientTooltipComponent> gatherTooltipComponents(ItemStack stack,
        List<? extends FormattedText> lines, Optional<TooltipComponent> image, int mouseX, int screenWidth,
        int screenHeight, FontRenderer font) {
        int width = 0;
        for (FormattedText line : lines) width = Math.max(width, font.width(line));
        int limit = 0;
        if (mouseX + MOUSE_GAP + width + 4 > screenWidth && mouseX - MOUSE_GAP - 4 - width < 4)
            limit = mouseX > screenWidth / 2 ? mouseX - MOUSE_GAP - 8 : screenWidth - MOUSE_GAP - 4 - mouseX;

        List<ClientTooltipComponent> parts = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            if (i == 1) image.ifPresent(drawing -> parts.add(ClientTooltipComponent.create(drawing)));
            FormattedText line = lines.get(i);
            if (limit > 0 && font.width(line) > limit)
                for (FormattedCharSequence part : font.split(line, limit)) parts.add(ClientTooltipComponent.create(part));
            else parts.add(ClientTooltipComponent.create(FormattedCharSequence.of(line)));
        }
        if (lines.size() <= 1) image.ifPresent(drawing -> parts.add(ClientTooltipComponent.create(drawing)));
        return parts;
    }
}
