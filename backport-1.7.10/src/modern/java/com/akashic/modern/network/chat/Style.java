package com.akashic.modern.network.chat;

import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

/** Cor, formato e ações de um texto. Os campos nulos são herdados de quem o contém. */
public record Style(TextColor color, Boolean bold, Boolean italic, Boolean underlined, Boolean strikethrough,
    Boolean obfuscated, ClickEvent clickEvent, HoverEvent hoverEvent, String insertion, ResourceLocation font) {

    public static final ResourceLocation DEFAULT_FONT = new ResourceLocation("minecraft", "default");
    public static final Style EMPTY = new Style(null, null, null, null, null, null, null, null, null, null);

    /**
     * Se o desenhista de letras entende §x seguido de seis dígitos, que dá a cor exata. O Angelica entende, e é ele
     * que desenha as letras no modpack.
     */
    private static volatile boolean exactLegacyColors = true;

    public static void setExactLegacyColors(boolean exact) {
        exactLegacyColors = exact;
    }

    public TextColor getColor() {
        return color;
    }

    public boolean isBold() {
        return Boolean.TRUE.equals(bold);
    }

    public boolean isItalic() {
        return Boolean.TRUE.equals(italic);
    }

    public boolean isUnderlined() {
        return Boolean.TRUE.equals(underlined);
    }

    public boolean isStrikethrough() {
        return Boolean.TRUE.equals(strikethrough);
    }

    public boolean isObfuscated() {
        return Boolean.TRUE.equals(obfuscated);
    }

    public ClickEvent getClickEvent() {
        return clickEvent;
    }

    public HoverEvent getHoverEvent() {
        return hoverEvent;
    }

    public String getInsertion() {
        return insertion;
    }

    public ResourceLocation getFont() {
        return font != null ? font : DEFAULT_FONT;
    }

    public Style withColor(TextColor v) {
        return new Style(
            v, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public Style withColor(int rgb) {
        return withColor(TextColor.fromRgb(rgb));
    }

    public Style withColor(EnumChatFormatting format) {
        return withColor(format == null ? null : TextColor.fromLegacyFormat(format));
    }

    public Style withBold(Boolean v) {
        return new Style(
            color, v, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public Style withItalic(Boolean v) {
        return new Style(
            color, bold, v, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public Style withUnderlined(Boolean v) {
        return new Style(color, bold, italic, v, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public Style withStrikethrough(Boolean v) {
        return new Style(color, bold, italic, underlined, v, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public Style withObfuscated(Boolean v) {
        return new Style(color, bold, italic, underlined, strikethrough, v, clickEvent, hoverEvent, insertion, font);
    }

    public Style withClickEvent(ClickEvent v) {
        return new Style(color, bold, italic, underlined, strikethrough, obfuscated, v, hoverEvent, insertion, font);
    }

    public Style withHoverEvent(HoverEvent v) {
        return new Style(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, v, insertion, font);
    }

    public Style withInsertion(String v) {
        return new Style(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, v, font);
    }

    public Style withFont(ResourceLocation v) {
        return new Style(
            color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, v);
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

    /** Como um código § no meio do texto: uma cor desliga os formatos que vieram antes dela. */
    public Style applyLegacyFormat(EnumChatFormatting format) {
        if (format == EnumChatFormatting.RESET) return EMPTY;
        return format.isColor() ? applyLegacyColor(TextColor.fromLegacyFormat(format)) : applyFormat(format);
    }

    Style applyLegacyColor(TextColor v) {
        return new Style(v, false, false, false, false, false, clickEvent, hoverEvent, insertion, font);
    }

    /** Completa o que falta neste estilo com {@code parent}. */
    public Style applyTo(Style parent) {
        if (this == EMPTY) return parent;
        if (parent == EMPTY) return this;
        return new Style(
            color != null ? color : parent.color,
            bold != null ? bold : parent.bold,
            italic != null ? italic : parent.italic,
            underlined != null ? underlined : parent.underlined,
            strikethrough != null ? strikethrough : parent.strikethrough,
            obfuscated != null ? obfuscated : parent.obfuscated,
            clickEvent != null ? clickEvent : parent.clickEvent,
            hoverEvent != null ? hoverEvent : parent.hoverEvent,
            insertion != null ? insertion : parent.insertion,
            font != null ? font : parent.font);
    }

    public boolean isEmpty() {
        return equals(EMPTY);
    }

    /** Códigos § deste estilo. */
    String codes() {
        StringBuilder s = new StringBuilder();
        if (color != null) {
            if (exactLegacyColors && !color.isInPalette()) {
                s.append("§x");
                for (char digit : String.format("%06x", color.getValue())
                    .toCharArray()) s.append('§')
                        .append(digit);
            } else s.append(color.toLegacyFormat());
        }
        if (isObfuscated()) s.append("§k");
        if (isBold()) s.append("§l");
        if (isStrikethrough()) s.append("§m");
        if (isUnderlined()) s.append("§n");
        if (isItalic()) s.append("§o");
        return s.toString();
    }

    /** Para o chat do 1.7.10, que só tem dezesseis cores e não guarda a inserção com shift. */
    ChatStyle toChat() {
        ChatStyle style = new ChatStyle();
        if (color != null) style.setColor(color.toLegacyFormat());
        style.setBold(bold)
            .setItalic(italic)
            .setUnderlined(underlined)
            .setStrikethrough(strikethrough)
            .setObfuscated(obfuscated);
        if (clickEvent != null) style.setChatClickEvent(clickEvent.toLegacy());
        if (hoverEvent != null) style.setChatHoverEvent(hoverEvent.toLegacy());
        return style;
    }

    static Style of(ChatStyle style) {
        Style s = EMPTY.withColor(style.getColor());
        if (style.getBold()) s = s.withBold(true);
        if (style.getItalic()) s = s.withItalic(true);
        if (style.getUnderlined()) s = s.withUnderlined(true);
        if (style.getStrikethrough()) s = s.withStrikethrough(true);
        if (style.getObfuscated()) s = s.withObfuscated(true);
        return s.withClickEvent(ClickEvent.of(style.getChatClickEvent()))
            .withHoverEvent(HoverEvent.of(style.getChatHoverEvent()));
    }
}
