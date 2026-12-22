package com.akashic.modern.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiIngame;

import com.akashic.modern.client.gui.components.SubtitleOverlay;
import com.akashic.modern.network.chat.Component;

/** O HUD do jogo moderno sobre o {@link GuiIngame} do 1.7.10. */
public final class Gui {

    public static final Gui INSTANCE = new Gui();

    private final SubtitleOverlay subtitles = new SubtitleOverlay();

    private Gui() {}

    private static GuiIngame hud() {
        return Minecraft.getMinecraft().ingameGUI;
    }

    public FontRenderer getFont() {
        return Minecraft.getMinecraft().fontRenderer;
    }

    public int getGuiTicks() {
        return hud().getUpdateCounter();
    }

    /** Mensagem acima da barra de itens. */
    public void setOverlayMessage(Component text, boolean animateColor) {
        hud().func_110326_a(text.getLegacy(), animateColor);
    }

    /** Quanto falta para sumir o nome do item escolhido, em ticks. */
    public int getToolHighlightTimer() {
        return hud().modern$getToolHighlightTimer();
    }

    public SubtitleOverlay getSubtitleOverlay() {
        return subtitles;
    }
}
