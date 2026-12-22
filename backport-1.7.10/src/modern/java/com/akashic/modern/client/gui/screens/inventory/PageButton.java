package com.akashic.modern.client.gui.screens.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.Button;
import com.akashic.modern.network.chat.CommonComponents;

/** Seta de virar página, tirada do livro do 1.7.10. */
public class PageButton extends Button {

    private static final ResourceLocation BOOK = new ResourceLocation("textures/gui/book.png");
    private static final int WIDTH = 23;
    private static final int HEIGHT = 13;
    private static final int TEXTURE_Y = 192;

    private final boolean isForward;
    private final boolean playTurnSound;

    public PageButton(int x, int y, boolean isForward, OnPress onPress, boolean playTurnSound) {
        super(x, y, WIDTH, HEIGHT, CommonComponents.EMPTY, onPress, DEFAULT_NARRATION);
        this.isForward = isForward;
        this.playTurnSound = playTurnSound;
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int u = isHoveredOrFocused() ? WIDTH : 0;
        graphics.blit(BOOK, getX(), getY(), u, isForward ? TEXTURE_Y : TEXTURE_Y + HEIGHT, WIDTH, HEIGHT);
    }

    /** O 1.7.10 não tem som de página; usa o de botão, como o livro dele. */
    @Override
    public void playDownSound(Minecraft minecraft) {
        if (playTurnSound) minecraft.getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1));
    }
}
