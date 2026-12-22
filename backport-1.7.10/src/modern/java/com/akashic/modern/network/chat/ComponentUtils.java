package com.akashic.modern.network.chat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import net.minecraft.entity.Entity;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

public final class ComponentUtils {

    public static final String DEFAULT_SEPARATOR_TEXT = ", ";
    public static final Component DEFAULT_SEPARATOR = Component.literal(DEFAULT_SEPARATOR_TEXT);

    private ComponentUtils() {}

    public static MutableComponent wrapInSquareBrackets(Component text) {
        return Component.translatableWithFallback("chat.square_brackets", "[%s]", text);
    }

    /**
     * No jogo moderno resolve seletores e placares dentro do texto. Os textos do port só têm letras e traduções, então
     * basta uma cópia.
     */
    public static MutableComponent updateForEntity(Object source, Component text, Entity entity, int depth)
        throws CommandSyntaxException {
        return text.copy();
    }

    /** O texto de uma mensagem do Brigadier. */
    public static Component fromMessage(Message message) {
        return message instanceof Component text ? text : Component.literal(message.getString());
    }

    public static MutableComponent mergeStyles(MutableComponent text, Style style) {
        return text.setStyle(
            text.getStyle()
                .applyTo(style));
    }

    public static <T> Component formatList(Collection<T> values, Function<T, Component> toText) {
        return formatList(values, DEFAULT_SEPARATOR, toText);
    }

    public static <T> MutableComponent formatList(Collection<? extends T> values, Component separator,
        Function<T, Component> toText) {
        List<Component> parts = new ArrayList<>();
        for (T value : values) {
            if (!parts.isEmpty()) parts.add(separator);
            parts.add(toText.apply(value));
        }
        MutableComponent out = Component.empty();
        parts.forEach(out::append);
        return out;
    }
}
