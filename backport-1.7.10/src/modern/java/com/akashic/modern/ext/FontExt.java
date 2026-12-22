package com.akashic.modern.ext;

import com.akashic.modern.network.chat.Component;
import net.minecraft.client.gui.FontRenderer;

/** Métodos do jogo moderno acrescentados a {@link FontRenderer}. */
public interface FontExt {

    private FontRenderer self() {
        return (FontRenderer) this;
    }

    default int width(String text) {
        return self().getStringWidth(text);
    }

    default int width(Component text) {
        return self().getStringWidth(text.getLegacy());
    }

    default int lineHeight() {
        return self().FONT_HEIGHT;
    }

    default int wordWrapHeight(String text, int width) {
        return self().splitStringWidth(text, width);
    }

    default String plainSubstrByWidth(String text, int width) {
        return self().trimStringToWidth(text, width);
    }

    default String plainSubstrByWidth(String text, int width, boolean fromEnd) {
        return self().trimStringToWidth(text, width, fromEnd);
    }

    default boolean isBidirectional() {
        return self().getBidiFlag();
    }
}
