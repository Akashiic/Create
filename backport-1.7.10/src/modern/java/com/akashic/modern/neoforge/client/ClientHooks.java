package com.akashic.modern.neoforge.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.network.chat.FormattedText;
import com.akashic.modern.util.FormattedCharSequence;
import com.akashic.modern.world.inventory.tooltip.TooltipComponent;
import com.akashic.modern.world.item.ItemDisplayContext;

/** Passos do cliente que o NeoForge abre aos mods. */
public final class ClientHooks {

    private static final int MOUSE_GAP = 12;

    private ClientHooks() {}

    public static BakedModel handleCameraTransforms(PoseStack poseStack, BakedModel model, ItemDisplayContext context,
        boolean leftHand) {
        return model.applyTransform(context, poseStack, leftHand);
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
