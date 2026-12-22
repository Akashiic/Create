package com.akashic.modern.client.gui.screens.inventory;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.Button;
import com.akashic.modern.client.resources.sounds.SimpleSoundInstance;
import com.akashic.modern.client.sounds.SoundManager;
import com.akashic.modern.network.chat.CommonComponents;
import com.akashic.modern.sounds.SoundEvents;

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

    @Override
    public void playDownSound(SoundManager sounds) {
        if (playTurnSound) sounds.play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
    }
}
