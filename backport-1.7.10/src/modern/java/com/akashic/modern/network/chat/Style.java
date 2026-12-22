package com.akashic.modern.network.chat;

import net.minecraft.util.EnumChatFormatting;

/** Cor e formato de um texto. Os campos nulos são herdados de quem o contém. */
public record Style(Integer color, Boolean bold, Boolean italic, Boolean underlined, Boolean strikethrough,
    Boolean obfuscated) {

    public static final Style EMPTY = new Style(null, null, null, null, null, null);

    /** Cores dos códigos §0 a §f. */
    private static final int[] PALETTE = { 0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00,
        0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF };

    public Style withColor(int rgb) {
        return new Style(rgb & 0xFFFFFF, bold, italic, underlined, strikethrough, obfuscated);
    }

    public Style withColor(EnumChatFormatting format) {
        return format == null ? new Style(null, bold, italic, underlined, strikethrough, obfuscated)
            : withColor(PALETTE[format.ordinal()]);
    }

    public Style withBold(Boolean v) {
        return new Style(color, v, italic, underlined, strikethrough, obfuscated);
    }

    public Style withItalic(Boolean v) {
        return new Style(color, bold, v, underlined, strikethrough, obfuscated);
    }

    public Style withUnderlined(Boolean v) {
        return new Style(color, bold, italic, v, strikethrough, obfuscated);
    }

    public Style withStrikethrough(Boolean v) {
        return new Style(color, bold, italic, underlined, v, obfuscated);
    }

    public Style withObfuscated(Boolean v) {
        return new Style(color, bold, italic, underlined, strikethrough, v);
    }

    public Style applyFormat(EnumChatFormatting format) {
        return switch (format) {
            case BOLD -> withBold(true);
            case ITALIC -> withItalic(true);
            case UNDERLINE -> withUnderlined(true);
            case STRIKETHROUGH -> withStrikethrough(true);
            case OBFUSCATED -> withObfuscated(true);
            case RESET -> EMPTY;
            default -> withColor(format);
        };
    }

    public Style applyFormats(EnumChatFormatting... formats) {
        Style s = this;
        for (EnumChatFormatting f : formats) s = s.applyFormat(f);
        return s;
    }

    /** Completa o que falta neste estilo com {@code parent}. */
    public Style applyTo(Style parent) {
        return new Style(
            color != null ? color : parent.color,
            bold != null ? bold : parent.bold,
            italic != null ? italic : parent.italic,
            underlined != null ? underlined : parent.underlined,
            strikethrough != null ? strikethrough : parent.strikethrough,
            obfuscated != null ? obfuscated : parent.obfuscated);
    }

    public boolean isEmpty() {
        return equals(EMPTY);
    }

    /** Códigos § deste estilo. Uma cor fora da paleta vira a mais próxima. */
    String codes() {
        StringBuilder s = new StringBuilder();
        if (color != null) s.append('§')
            .append(Integer.toHexString(nearest(color)));
        if (Boolean.TRUE.equals(obfuscated)) s.append("§k");
        if (Boolean.TRUE.equals(bold)) s.append("§l");
        if (Boolean.TRUE.equals(strikethrough)) s.append("§m");
        if (Boolean.TRUE.equals(underlined)) s.append("§n");
        if (Boolean.TRUE.equals(italic)) s.append("§o");
        return s.toString();
    }

    private static int nearest(int rgb) {
        int best = 0;
        long bestDistance = Long.MAX_VALUE;
        for (int i = 0; i < PALETTE.length; i++) {
            long r = (rgb >> 16 & 255) - (PALETTE[i] >> 16 & 255);
            long g = (rgb >> 8 & 255) - (PALETTE[i] >> 8 & 255);
            long b = (rgb & 255) - (PALETTE[i] & 255);
            long d = r * r + g * g + b * b;
            if (d < bestDistance) {
                bestDistance = d;
                best = i;
            }
        }
        return best;
    }
}
