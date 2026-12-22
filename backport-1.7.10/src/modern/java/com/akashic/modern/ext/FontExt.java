package com.akashic.modern.ext;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import org.joml.Matrix4f;

import com.akashic.modern.client.StringSplitter;
import com.akashic.modern.client.gui.font.FontSet;
import com.akashic.modern.client.gui.font.TextRenderer;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.network.chat.CommonComponents;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.FormattedText;
import com.akashic.modern.network.chat.Style;
import com.akashic.modern.util.FormattedCharSequence;
import com.akashic.modern.util.Mth;

/** Métodos do jogo moderno acrescentados a {@link FontRenderer}. */
public interface FontExt {

    enum DisplayMode {
        NORMAL,
        /** Aparece através das paredes. */
        SEE_THROUGH,
        /** Fica na frente do que estiver no mesmo plano. */
        POLYGON_OFFSET
    }

    private FontRenderer self() {
        return (FontRenderer) this;
    }

    /** Começo e fim da letra na página Unicode, em pontos. Implementado no mixin, porque o campo é protegido. */
    default byte modern$getUnicodeWidth(char c) {
        throw new AssertionError();
    }

    default FontSet getFontSet(ResourceLocation font) {
        return FontSet.of(self());
    }

    default StringSplitter getSplitter() {
        FontSet font = getFontSet(Style.DEFAULT_FONT);
        return new StringSplitter((codePoint, style) -> font.getGlyphInfo(codePoint, false)
            .getAdvance(style.isBold()));
    }

    default int lineHeight() {
        return self().FONT_HEIGHT;
    }

    // Medidas

    default int width(String text) {
        return Mth.ceil(getSplitter().stringWidth(text));
    }

    default int width(FormattedText text) {
        return Mth.ceil(getSplitter().stringWidth(text));
    }

    default int width(FormattedCharSequence text) {
        return Mth.ceil(getSplitter().stringWidth(text));
    }

    default int wordWrapHeight(String text, int width) {
        return lineHeight() * getSplitter().splitLines(text, width, Style.EMPTY)
            .size();
    }

    default int wordWrapHeight(FormattedText text, int width) {
        return lineHeight() * getSplitter().splitLines(text, width, Style.EMPTY)
            .size();
    }

    default String plainSubstrByWidth(String text, int width) {
        return getSplitter().plainHeadByWidth(text, width, Style.EMPTY);
    }

    default String plainSubstrByWidth(String text, int width, boolean fromEnd) {
        return fromEnd ? getSplitter().plainTailByWidth(text, width, Style.EMPTY) : plainSubstrByWidth(text, width);
    }

    default FormattedText substrByWidth(FormattedText text, int width) {
        return getSplitter().headByWidth(text, width, Style.EMPTY);
    }

    default FormattedText ellipsize(FormattedText text, int width) {
        FormattedText head = substrByWidth(text, width - width(CommonComponents.ELLIPSIS));
        return FormattedText.composite(head, CommonComponents.ELLIPSIS);
    }

    default List<FormattedCharSequence> split(FormattedText text, int width) {
        return getSplitter().splitLines(text, width, Style.EMPTY)
            .stream()
            .map(FormattedCharSequence::of)
            .toList();
    }

    default boolean isBidirectional() {
        return self().getBidiFlag();
    }

    default String bidirectionalShaping(String text) {
        return text;
    }

    // Desenho

    default int drawInBatch(String text, float x, float y, int color, boolean shadow, Matrix4f pose,
        MultiBufferSource buffer, DisplayMode mode, int background, int light) {
        return text == null ? 0
            : drawInBatch(FormattedCharSequence.of(text), x, y, color, shadow, pose, buffer, mode, background, light);
    }

    default int drawInBatch(String text, float x, float y, int color, boolean shadow, Matrix4f pose,
        MultiBufferSource buffer, DisplayMode mode, int background, int light, boolean bidirectional) {
        return drawInBatch(text, x, y, color, shadow, pose, buffer, mode, background, light);
    }

    default int drawInBatch(Component text, float x, float y, int color, boolean shadow, Matrix4f pose,
        MultiBufferSource buffer, DisplayMode mode, int background, int light) {
        return drawInBatch(text.getVisualOrderText(), x, y, color, shadow, pose, buffer, mode, background, light);
    }

    default int drawInBatch(FormattedCharSequence text, float x, float y, int color, boolean shadow, Matrix4f pose,
        MultiBufferSource buffer, DisplayMode mode, int background, int light) {
        return TextRenderer
            .draw(getFontSet(Style.DEFAULT_FONT), text, x, y, color, shadow, pose, buffer, mode, background, light);
    }

    default void drawInBatch8xOutline(FormattedCharSequence text, float x, float y, int color, int outline,
        Matrix4f pose, MultiBufferSource buffer, int light) {
        TextRenderer.drawOutlined(getFontSet(Style.DEFAULT_FONT), text, x, y, color, outline, pose, buffer, light);
    }
}
