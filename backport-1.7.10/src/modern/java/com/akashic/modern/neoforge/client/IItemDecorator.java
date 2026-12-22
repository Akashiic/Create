package com.akashic.modern.neoforge.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.client.gui.GuiGraphics;

/** Desenho extra sobre um item nas telas. */
@FunctionalInterface
public interface IItemDecorator {

    /** @return se mexeu no estado do OpenGL */
    boolean render(GuiGraphics graphics, FontRenderer font, ItemStack stack, int xOffset, int yOffset);
}
