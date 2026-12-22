package com.akashic.modern.util;

import java.util.Optional;

import net.minecraft.util.EnumChatFormatting;

import com.akashic.modern.network.chat.FormattedText;
import com.akashic.modern.network.chat.Style;
import com.akashic.modern.network.chat.TextColor;

/** Percorre textos letra por letra, com ou sem os códigos § dentro deles. */
public final class StringDecomposer {

    private static final EnumChatFormatting[] FORMATS = EnumChatFormatting.values();
    private static final String CODES = "0123456789abcdefklmnor";
    /** §x e mais seis pares § e dígito. */
    private static final int EXACT_COLOR_LENGTH = 14;

    private StringDecomposer() {}

    public static boolean iterate(String text, Style style, FormattedCharSink sink) {
        for (int i = 0; i < text.length();) {
            int c = codePoint(text, i);
            if (!sink.accept(i, style, c)) return false;
            i += Character.charCount(text.codePointAt(i));
        }
        return true;
    }

    public static boolean iterateFormatted(String text, Style style, FormattedCharSink sink) {
        return iterateFormatted(text, 0, style, style, sink);
    }

    /** @param reset estilo a que o código §r volta */
    public static boolean iterateFormatted(String text, int start, Style style, Style reset, FormattedCharSink sink) {
        Style current = style;
        for (int i = start; i < text.length();) {
            if (text.charAt(i) == '§') {
                if (i + 1 >= text.length()) break;
                TextColor exact = exactColor(text, i);
                if (exact != null) {
                    current = current.applyFormats(EnumChatFormatting.RESET)
                        .withColor(exact)
                        .applyTo(actionsOf(current));
                    i += EXACT_COLOR_LENGTH;
                    continue;
                }
                EnumChatFormatting format = format(text.charAt(i + 1));
                if (format == EnumChatFormatting.RESET) current = reset;
                else if (format != null) current = current.applyLegacyFormat(format);
                i += 2;
                continue;
            }
            if (!sink.accept(i, current, codePoint(text, i))) return false;
            i += Character.charCount(text.codePointAt(i));
        }
        return true;
    }

    public static boolean iterateFormatted(FormattedText text, Style style, FormattedCharSink sink) {
        return text.visit(
            (s, part) -> iterateFormatted(part, 0, s, s, sink) ? Optional.empty() : FormattedText.STOP_ITERATION,
            style)
            .isEmpty();
    }

    /** O texto sem os códigos §. */
    public static String getPlainText(FormattedText text) {
        StringBuilder out = new StringBuilder();
        iterateFormatted(text, Style.EMPTY, (i, s, c) -> {
            out.appendCodePoint(c);
            return true;
        });
        return out.toString();
    }

    /** O que não é cor nem formato: clique, dica, inserção e fonte. */
    private static Style actionsOf(Style s) {
        return Style.EMPTY.withClickEvent(s.clickEvent())
            .withHoverEvent(s.hoverEvent())
            .withInsertion(s.insertion())
            .withFont(s.font());
    }

    /** Metade de um caractere de dois lugares, sem a outra, vira o sinal de desconhecido. */
    private static int codePoint(String text, int i) {
        int c = text.codePointAt(i);
        return c >= Character.MIN_SURROGATE && c <= Character.MAX_SURROGATE ? 0xFFFD : c;
    }

    private static EnumChatFormatting format(char code) {
        int i = CODES.indexOf(Character.toLowerCase(code));
        return i < 0 ? null : FORMATS[i];
    }

    private static TextColor exactColor(String text, int i) {
        if (i + EXACT_COLOR_LENGTH > text.length() || Character.toLowerCase(text.charAt(i + 1)) != 'x') return null;
        int rgb = 0;
        for (int p = i + 2; p < i + EXACT_COLOR_LENGTH; p += 2) {
            int digit = Character.digit(text.charAt(p + 1), 16);
            if (text.charAt(p) != '§' || digit < 0) return null;
            rgb = rgb << 4 | digit;
        }
        return TextColor.fromRgb(rgb);
    }
}
