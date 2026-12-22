package com.akashic.modern.network.chat;

import java.util.List;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

/** Texto com estilo, traduzível, como no jogo moderno. {@link #toChat} e {@link #getLegacy} o levam ao 1.7.10. */
public interface Component {

    static MutableComponent literal(String text) {
        return new MutableComponent(new MutableComponent.Literal(text));
    }

    static MutableComponent translatable(String key, Object... args) {
        return new MutableComponent(new MutableComponent.Translatable(key, null, args));
    }

    static MutableComponent translatableWithFallback(String key, String fallback, Object... args) {
        return new MutableComponent(new MutableComponent.Translatable(key, fallback, args));
    }

    static MutableComponent empty() {
        return literal("");
    }

    static Component nullToEmpty(String text) {
        return text == null ? empty() : literal(text);
    }

    /** Embrulha um texto do 1.7.10. */
    static MutableComponent of(IChatComponent chat) {
        return literal(chat.getFormattedText());
    }

    Style getStyle();

    /** Texto traduzido, sem as marcas de estilo. */
    String getString();

    /** Texto traduzido com os códigos § de estilo, para desenhar com a fonte do 1.7.10. */
    String getLegacy();

    List<Component> getSiblings();

    MutableComponent copy();

    /** Só o próprio texto e estilo, sem os irmãos. */
    MutableComponent plainCopy();

    /** Para o chat. A tradução é feita pelo cliente que receber. */
    default IChatComponent toChat() {
        return new ChatComponentText(getLegacy());
    }
}
