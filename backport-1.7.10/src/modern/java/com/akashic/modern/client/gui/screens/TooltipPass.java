package com.akashic.modern.client.gui.screens;

import java.util.List;

import net.minecraft.client.Minecraft;

import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.util.FormattedCharSequence;

/** A dica de um componente, guardada para sair por cima da tela inteira. */
public final class TooltipPass {

    private static List<FormattedCharSequence> pending;

    private TooltipPass() {}

    public static void set(List<FormattedCharSequence> lines) {
        pending = lines;
    }

    public static void render(GuiGraphics graphics, int mouseX, int mouseY) {
        List<FormattedCharSequence> lines = pending;
        pending = null;
        if (lines != null) graphics.renderTooltip(Minecraft.getMinecraft().fontRenderer, lines, mouseX, mouseY);
    }
}
