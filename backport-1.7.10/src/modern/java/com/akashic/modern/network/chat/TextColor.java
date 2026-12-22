package com.akashic.modern.network.chat;

import net.minecraft.util.EnumChatFormatting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

/** Cor de um texto: uma das dezesseis com nome ou qualquer RGB. */
public final class TextColor {

    /** Cores dos códigos §0 a §f. */
    private static final int[] PALETTE = { 0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00,
        0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF };

    public static final Codec<TextColor> CODEC = Codec.STRING.comapFlatMap(TextColor::parseColor, TextColor::serialize);

    private final int value;
    /** Posição na paleta, ou -1 quando a cor foi dada por número. */
    private final int index;

    private TextColor(int value, int index) {
        this.value = value & 0xFFFFFF;
        this.index = index;
    }

    public static TextColor fromRgb(int rgb) {
        return new TextColor(rgb, -1);
    }

    /** @return {@code null} para os formatos que não são cor */
    public static TextColor fromLegacyFormat(EnumChatFormatting format) {
        return format.isColor() ? new TextColor(PALETTE[format.ordinal()], format.ordinal()) : null;
    }

    static TextColor fromIndex(int index) {
        return new TextColor(PALETTE[index], index);
    }

    public static DataResult<TextColor> parseColor(String text) {
        if (text.startsWith("#")) {
            try {
                int rgb = Integer.parseInt(text.substring(1), 16);
                if (rgb >= 0 && rgb <= 0xFFFFFF) return DataResult.success(fromRgb(rgb));
            } catch (NumberFormatException ignored) {}
            return DataResult.error(() -> "Cor inválida: " + text);
        }
        EnumChatFormatting format = EnumChatFormatting.getValueByName(text);
        TextColor color = format == null ? null : fromLegacyFormat(format);
        return color == null ? DataResult.error(() -> "Cor desconhecida: " + text) : DataResult.success(color);
    }

    public int getValue() {
        return value;
    }

    public String serialize() {
        return index >= 0 ? EnumChatFormatting.values()[index].getFriendlyName() : String.format("#%06X", value);
    }

    /** O código § mais próximo, para onde só cabem as dezesseis cores. */
    public EnumChatFormatting toLegacyFormat() {
        return EnumChatFormatting.values()[index >= 0 ? index : nearest(value)];
    }

    /** Verdadeiro se um código § de uma letra diz exatamente esta cor. */
    boolean isInPalette() {
        return index >= 0 || PALETTE[nearest(value)] == value;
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

    @Override
    public boolean equals(Object o) {
        return o instanceof TextColor c && c.value == value;
    }

    @Override
    public int hashCode() {
        return value;
    }

    @Override
    public String toString() {
        return serialize();
    }
}
