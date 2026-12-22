package com.akashic.modern.network.chat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

import com.akashic.modern.util.FormattedCharSequence;
import com.akashic.modern.util.StringDecomposer;

public class MutableComponent implements Component {

    sealed interface Contents permits Literal, Translatable, Keybind {}

    record Literal(String text) implements Contents {}

    record Translatable(String key, String fallback, Object[] args) implements Contents {

        @Override
        public boolean equals(Object o) {
            return o instanceof Translatable t && t.key.equals(key)
                && Objects.equals(t.fallback, fallback)
                && Arrays.equals(t.args, args);
        }

        @Override
        public int hashCode() {
            return key.hashCode() * 31 + Arrays.hashCode(args);
        }
    }

    record Keybind(String name) implements Contents {}

    /** Dá o nome da tecla de uma ação. O cliente instala; no servidor aparece o próprio nome da ação. */
    private static volatile UnaryOperator<String> keyNames = UnaryOperator.identity();

    public static void setKeyNames(UnaryOperator<String> names) {
        keyNames = names;
    }

    private static final Pattern ARGUMENT = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    /** O arquivo de idioma do 1.7.10 não aceita quebras de linha; elas chegam com este caractere no lugar. */
    public static final char NEWLINE = '\u2028';

    private final Contents contents;
    private final List<Component> siblings;
    private Style style;

    MutableComponent(Contents contents) {
        this(contents, new ArrayList<>(), Style.EMPTY);
    }

    MutableComponent(Contents contents, List<Component> siblings, Style style) {
        this.contents = contents;
        this.siblings = siblings;
        this.style = style;
    }

    public MutableComponent append(String text) {
        return append(Component.literal(text));
    }

    public MutableComponent append(Component other) {
        siblings.add(other);
        return this;
    }

    public MutableComponent setStyle(Style style) {
        this.style = style;
        return this;
    }

    public MutableComponent withStyle(EnumChatFormatting format) {
        return setStyle(style.applyFormat(format));
    }

    public MutableComponent withStyle(EnumChatFormatting... formats) {
        return setStyle(style.applyFormats(formats));
    }

    public MutableComponent withStyle(Style other) {
        return setStyle(other.applyTo(style));
    }

    public MutableComponent withStyle(UnaryOperator<Style> change) {
        return setStyle(change.apply(style));
    }

    public MutableComponent withColor(int rgb) {
        return setStyle(style.withColor(rgb));
    }

    @Override
    public Style getStyle() {
        return style;
    }

    @Override
    public List<Component> getSiblings() {
        return siblings;
    }

    @Override
    public MutableComponent copy() {
        return new MutableComponent(contents, new ArrayList<>(siblings), style);
    }

    @Override
    public MutableComponent plainCopy() {
        return new MutableComponent(contents);
    }

    Contents contents() {
        return contents;
    }

    /** Chave de tradução, ou {@code null} se o texto for literal. */
    public String getKey() {
        return contents instanceof Translatable t ? t.key : null;
    }

    @Override
    public <T> Optional<T> visit(ContentConsumer<T> consumer) {
        return visit((s, text) -> consumer.accept(text), Style.EMPTY);
    }

    @Override
    public <T> Optional<T> visit(StyledContentConsumer<T> consumer, Style parent) {
        Style own = style.applyTo(parent);
        Optional<T> result = switch (contents) {
            case Literal l -> consumer.accept(own, l.text);
            case Keybind k -> consumer.accept(own, keyNames.apply(k.name));
            case Translatable t -> translate(consumer, t, own);
        };
        for (Component c : siblings) {
            if (result.isPresent()) return result;
            result = c.visit(consumer, own);
        }
        return result;
    }

    private static <T> Optional<T> translate(StyledContentConsumer<T> consumer, Translatable t, Style own) {
        String pattern = StatCollector.canTranslate(t.key) ? StatCollector.translateToLocal(t.key)
            : t.fallback != null ? t.fallback : t.key;
        pattern = pattern.replace(NEWLINE, '\n');
        Matcher m = ARGUMENT.matcher(pattern);
        int next = 0, from = 0;
        while (m.find()) {
            Optional<T> result = m.start() == from ? Optional.empty()
                : consumer.accept(own, pattern.substring(from, m.start()));
            if (result.isPresent()) return result;
            from = m.end();
            if (m.group(2)
                .equals("%")) result = consumer.accept(own, "%");
            else {
                int index = m.group(1) != null ? Integer.parseInt(m.group(1)) - 1 : next++;
                Object arg = index >= 0 && index < t.args.length ? t.args[index] : m.group();
                result = arg instanceof FormattedText c ? c.visit(consumer, own)
                    : consumer.accept(own, String.valueOf(arg));
            }
            if (result.isPresent()) return result;
        }
        return from == pattern.length() ? Optional.empty() : consumer.accept(own, pattern.substring(from));
    }

    @Override
    public String getString() {
        if (contents instanceof Literal l && siblings.isEmpty()) return l.text;
        StringBuilder out = new StringBuilder();
        visit(text -> {
            out.append(text);
            return Optional.empty();
        });
        return out.toString();
    }

    @Override
    public String getLegacy() {
        StringBuilder out = new StringBuilder();
        String[] last = { "" };
        visit((s, text) -> {
            if (text.isEmpty()) return Optional.empty();
            String codes = s.codes();
            if (!codes.equals(last[0])) {
                // "§r" desfaz o que o trecho anterior ligou, porque negrito e itálico não têm código para desligar.
                if (out.length() > 0) out.append("§r");
                out.append(codes);
                last[0] = codes;
            }
            out.append(text);
            // Um código § no próprio texto muda o estilo sem passar por aqui.
            if (text.indexOf('§') >= 0) last[0] = null;
            return Optional.empty();
        }, Style.EMPTY);
        return out.toString();
    }

    @Override
    public FormattedCharSequence getVisualOrderText() {
        return sink -> StringDecomposer.iterateFormatted(this, Style.EMPTY, sink);
    }

    @Override
    public IChatComponent toChat() {
        IChatComponent out = switch (contents) {
            // O estilo do chat só tem dezesseis cores; a exata vai no próprio texto.
            case Literal l -> new ChatComponentText(
                style.color() == null || style.color()
                    .isInPalette() ? l.text : style.codes() + l.text);
            case Keybind k -> new ChatComponentTranslation(k.name);
            case Translatable t -> t.fallback != null && !StatCollector.canTranslate(t.key)
                ? new ChatComponentText(t.fallback)
                : new ChatComponentTranslation(
                    t.key,
                    Arrays.stream(t.args)
                        .map(a -> a instanceof Component c ? c.toChat() : a)
                        .toArray());
        };
        out.setChatStyle(style.toChat());
        for (Component c : siblings) out.appendSibling(c.toChat());
        return out;
    }

    static MutableComponent fromChat(IChatComponent chat) {
        MutableComponent out = switch (chat) {
            case ChatComponentText t -> Component.literal(t.getChatComponentText_TextValue());
            case ChatComponentTranslation t -> Component.translatable(
                t.getKey(),
                Arrays.stream(t.getFormatArgs())
                    .map(a -> a instanceof IChatComponent c ? fromChat(c) : a)
                    .toArray());
            default -> Component.literal(chat.getUnformattedTextForChat());
        };
        out.setStyle(Style.of(chat.getChatStyle()));
        for (Object sibling : chat.getSiblings()) out.append(fromChat((IChatComponent) sibling));
        return out;
    }

    @Override
    public String toString() {
        return getString();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof MutableComponent m && m.contents.equals(contents)
            && m.style.equals(style)
            && m.siblings.equals(siblings);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contents, style, siblings);
    }
}
