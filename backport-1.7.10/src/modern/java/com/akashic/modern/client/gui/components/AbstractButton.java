package com.akashic.modern.client.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.blaze3d.systems.RenderSystem;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.util.Mth;

/** Botão com a cara dos do jogo. */
public abstract class AbstractButton extends AbstractWidget {

    protected static final int TEXT_MARGIN = 2;
    private static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");

    public AbstractButton(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    public abstract void onPress();

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.setColor(1, 1, 1, alpha);
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        int state = !active ? 0 : isHoveredOrFocused() ? 2 : 1;
        graphics.blitNineSliced(WIDGETS, getX(), getY(), getWidth(), getHeight(), 3, 0, 46 + state * 20, 200, 20);
        graphics.setColor(1, 1, 1, 1);
        renderString(graphics, Minecraft.getMinecraft().fontRenderer, getFGColor() | Mth.ceil(alpha * 255) << 24);
    }

    /** As cores dos botões do 1.7.10, para combinar com o resto do jogo. */
    @Override
    public int getFGColor() {
        return !active ? 0xA0A0A0 : isHoveredOrFocused() ? 0xFFFFA0 : 0xE0E0E0;
    }

    public void renderString(GuiGraphics graphics, FontRenderer font, int color) {
        renderScrollingString(
            graphics,
            font,
            getMessage(),
            getX() + TEXT_MARGIN,
            getY(),
            getX() + getWidth() - TEXT_MARGIN,
            getY() + getHeight(),
            color);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        onPress();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean select = keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER
            || keyCode == InputConstants.KEY_SPACE;
        if (!active || !visible || !select) return false;
        playDownSound(Minecraft.getMinecraft()
            .getSoundManager());
        onPress();
        return true;
    }
}
