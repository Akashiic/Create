package com.akashic.modern.ext;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.events.GuiEventListener;
import com.akashic.modern.network.chat.CommonComponents;
import com.akashic.modern.network.chat.Component;

/** Métodos do jogo moderno acrescentados a {@link GuiScreen}. As telas do port os trocam pelos delas. */
public interface ScreenExt {

    private GuiScreen self() {
        return (GuiScreen) this;
    }

    default Component getTitle() {
        return CommonComponents.EMPTY;
    }

    default Minecraft getMinecraft() {
        return self().mc;
    }

    default void init(Minecraft minecraft, int width, int height) {
        self().setWorldAndResolution(minecraft, width, height);
    }

    default void resize(Minecraft minecraft, int width, int height) {
        self().setWorldAndResolution(minecraft, width, height);
    }

    default void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.flush();
        self().drawScreen(mouseX, mouseY, partialTick);
    }

    default void tick() {
        self().updateScreen();
    }

    default void removed() {
        self().onGuiClosed();
    }

    default void onClose() {
        Minecraft.getMinecraft()
            .displayGuiScreen(null);
    }

    default boolean isPauseScreen() {
        return self().doesGuiPauseGame();
    }

    default List<? extends GuiEventListener> children() {
        return List.of();
    }

    default GuiEventListener getFocused() {
        return null;
    }
}
