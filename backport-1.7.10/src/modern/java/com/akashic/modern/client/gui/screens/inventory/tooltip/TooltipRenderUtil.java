package com.akashic.modern.client.gui.screens.inventory.tooltip;

import com.akashic.modern.client.gui.GuiGraphics;

/** Fundo das dicas. */
public final class TooltipRenderUtil {

    public static final int BACKGROUND = 0xF0100010;
    public static final int BORDER_TOP = 0x505000FF;
    public static final int BORDER_BOTTOM = 0x5028007F;

    private static final int PADDING = 3;

    private TooltipRenderUtil() {}

    public static void renderTooltipBackground(GuiGraphics graphics, int x, int y, int width, int height, int z) {
        renderTooltipBackground(graphics, x, y, width, height, z, BACKGROUND, BACKGROUND, BORDER_TOP, BORDER_BOTTOM);
    }

    public static void renderTooltipBackground(GuiGraphics graphics, int x, int y, int width, int height, int z,
        int backgroundTop, int backgroundBottom, int borderTop, int borderBottom) {
        int left = x - PADDING, top = y - PADDING;
        int right = x + width + PADDING, bottom = y + height + PADDING;
        // Um retângulo com os quatro cantos cortados.
        graphics.fillGradient(left, top - 1, right, top, z, backgroundTop, backgroundTop);
        graphics.fillGradient(left, bottom, right, bottom + 1, z, backgroundBottom, backgroundBottom);
        graphics.fillGradient(left, top, right, bottom, z, backgroundTop, backgroundBottom);
        graphics.fillGradient(left - 1, top, left, bottom, z, backgroundTop, backgroundBottom);
        graphics.fillGradient(right, top, right + 1, bottom, z, backgroundTop, backgroundBottom);
        // A moldura, por dentro.
        graphics.fillGradient(left, top + 1, left + 1, bottom - 1, z, borderTop, borderBottom);
        graphics.fillGradient(right - 1, top + 1, right, bottom - 1, z, borderTop, borderBottom);
        graphics.fillGradient(left, top, right, top + 1, z, borderTop, borderTop);
        graphics.fillGradient(left, bottom - 1, right, bottom, z, borderBottom, borderBottom);
    }
}
