package com.akashic.modern.network.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

public class MutableComponent implements Component {

    sealed interface Contents permits Literal, Translatable {}

    record Literal(String text) implements Contents {}

    record Translatable(String key, String fallback, Object[] args) implements Contents {}

    private static final Pattern ARGUMENT = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    private final Contents contents;
    private final List<Component> siblings;
    private Style style;

    MutableComponent(Contents contents) {
        this(contents, new ArrayList<>(), Style.EMPTY);
    }

    private MutableComponent(Contents contents, List<Component> siblings, Style style) {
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
    public String getString() {
        StringBuilder out = new StringBuilder();
        write(out, null);
        return out.toString();
    }

    @Override
    public String getLegacy() {
        StringBuilder out = new StringBuilder();
        write(out, Style.EMPTY);
        return out.toString();
    }

    /** @param parent estilo herdado, ou {@code null} para escrever sem estilo */
    private void write(StringBuilder out, Style parent) {
        Style own = parent == null ? null : style.applyTo(parent);
        switch (contents) {
            case Literal l -> text(out, l.text, own);
            case Translatable t -> translate(out, t, own);
        }
        for (Component c : siblings) writeOther(out, c, own);
    }

    private static void writeOther(StringBuilder out, Component c, Style own) {
        if (c instanceof MutableComponent m) m.write(out, own);
        else text(out, own == null ? c.getString() : c.getLegacy(), own);
    }

    private static void text(StringBuilder out, String text, Style style) {
        if (text.isEmpty()) return;
        if (style == null) {
            out.append(text);
            return;
        }
        String codes = style.codes();
        // "§r" desfaz o que o trecho anterior ligou, porque negrito e itálico não têm código para desligar.
        if (out.length() > 0 || !codes.isEmpty()) out.append("§r");
        out.append(codes)
            .append(text);
    }

    private static void translate(StringBuilder out, Translatable t, Style own) {
        String pattern = StatCollector.canTranslate(t.key) ? StatCollector.translateToLocal(t.key)
            : t.fallback != null ? t.fallback : t.key;
        pattern = pattern.replace(NEWLINE, '\n');
        Matcher m = ARGUMENT.matcher(pattern);
        int next = 0, from = 0;
        while (m.find()) {
            text(out, pattern.substring(from, m.start()), own);
            from = m.end();
            if (m.group(2)
                .equals("%")) {
                text(out, "%", own);
                continue;
            }
            int index = m.group(1) != null ? Integer.parseInt(m.group(1)) - 1 : next++;
            Object arg = index >= 0 && index < t.args.length ? t.args[index] : m.group();
            if (arg instanceof Component c) writeOther(out, c, own);
            else text(out, String.valueOf(arg), own);
        }
        text(out, pattern.substring(from), own);
    }

    /** O arquivo de idioma do 1.7.10 não aceita quebras de linha; elas chegam com este caractere no lugar. */
    public static final char NEWLINE = '\u2028';

    @Override
    public String toString() {
        return getString();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof MutableComponent m && m.getLegacy()
            .equals(getLegacy());
    }

    @Override
    public int hashCode() {
        return getLegacy().hashCode();
    }
}
