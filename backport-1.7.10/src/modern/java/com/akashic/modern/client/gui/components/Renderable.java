package com.akashic.modern.client.gui.components;

import com.akashic.modern.client.gui.GuiGraphics;

/** Algo que se desenha em uma tela. */
@FunctionalInterface
public interface Renderable {

    void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick);
}
