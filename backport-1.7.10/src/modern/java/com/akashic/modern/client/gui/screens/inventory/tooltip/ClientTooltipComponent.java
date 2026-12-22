package com.akashic.modern.client.gui.screens.inventory.tooltip;

import net.minecraft.client.gui.FontRenderer;

import org.joml.Matrix4f;

import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.ext.FontExt;
import com.akashic.modern.util.FormattedCharSequence;
import com.akashic.modern.world.inventory.tooltip.TooltipComponent;

/** Um pedaço de dica: uma linha de texto ou um desenho. */
public interface ClientTooltipComponent {

    static ClientTooltipComponent create(FormattedCharSequence text) {
        return new Text(text);
    }

    static ClientTooltipComponent create(TooltipComponent component) {
        if (component instanceof ClientTooltipComponent client) return client;
        throw new IllegalArgumentException("Dica sem desenho: " + component);
    }

    int getHeight();

    int getWidth(FontRenderer font);

    default void renderText(FontRenderer font, int x, int y, Matrix4f pose, MultiBufferSource.BufferSource buffer) {}

    default void renderImage(FontRenderer font, int x, int y, GuiGraphics graphics) {}

    record Text(FormattedCharSequence text) implements ClientTooltipComponent {

        @Override
        public int getHeight() {
            return 10;
        }

        @Override
        public int getWidth(FontRenderer font) {
            return font.width(text);
        }

        @Override
        public void renderText(FontRenderer font, int x, int y, Matrix4f pose, MultiBufferSource.BufferSource buffer) {
            font.drawInBatch(
                text,
                x,
                y,
                -1,
                true,
                pose,
                buffer,
                FontExt.DisplayMode.NORMAL,
                0,
                LightTexture.FULL_BRIGHT);
        }
    }
}
