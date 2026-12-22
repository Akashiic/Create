package com.akashic.modern.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.blaze3d.systems.RenderSystem;
import com.akashic.modern.client.gui.components.SubtitleOverlay;
import com.akashic.modern.network.chat.Component;

/** O HUD do jogo moderno sobre o {@link GuiIngame} do 1.7.10. */
public class Gui {

    public static final Gui INSTANCE = new Gui(Minecraft.getMinecraft());

    private final SubtitleOverlay subtitles = new SubtitleOverlay();

    /** Para quem herda só para usar os desenhos do HUD. */
    protected Gui(Minecraft minecraft) {}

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

    public void setTimes(int fadeIn, int stay, int fadeOut) {
        Titles.INSTANCE.setTimes(fadeIn, stay, fadeOut);
    }

    public void setSubtitle(Component text) {
        Titles.INSTANCE.setSubtitle(text);
    }

    public void setTitle(Component text) {
        Titles.INSTANCE.setTitle(text);
    }

    public void clear() {
        Titles.INSTANCE.clear();
    }

    /** Quanto falta para sumir o nome do item escolhido, em ticks. */
    public int getToolHighlightTimer() {
        return hud().modern$getToolHighlightTimer();
    }

    public SubtitleOverlay getSubtitleOverlay() {
        return subtitles;
    }

    /** Cobre a tela inteira com uma textura. */
    protected void renderTextureOverlay(GuiGraphics graphics, ResourceLocation texture, float alpha) {
        int width = graphics.guiWidth(), height = graphics.guiHeight();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        graphics.setColor(1, 1, 1, alpha);
        graphics.blit(texture, 0, 0, -90, 0, 0, width, height, width, height);
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        graphics.setColor(1, 1, 1, 1);
    }
}
