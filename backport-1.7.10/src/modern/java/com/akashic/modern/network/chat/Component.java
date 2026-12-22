package com.akashic.modern.network.chat;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import net.minecraft.util.IChatComponent;

import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.util.FormattedCharSequence;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.mojang.brigadier.Message;
import com.mojang.serialization.JsonOps;

/** Texto com estilo, traduzível, como no jogo moderno. {@link #toChat} e {@link #getLegacy} o levam ao 1.7.10. */
public interface Component extends FormattedText, Message {

    static MutableComponent literal(String text) {
        return new MutableComponent(new MutableComponent.Literal(text));
    }

    static MutableComponent translatable(String key, Object... args) {
        return new MutableComponent(new MutableComponent.Translatable(key, null, args));
    }

    static MutableComponent translatableWithFallback(String key, String fallback, Object... args) {
        return new MutableComponent(new MutableComponent.Translatable(key, fallback, args));
    }

    /** O nome da tecla que o jogador escolheu para uma ação, como "key.jump". */
    static MutableComponent keybind(String name) {
        return new MutableComponent(new MutableComponent.Keybind(name));
    }

    static MutableComponent empty() {
        return literal("");
    }

    static Component nullToEmpty(String text) {
        return text == null ? empty() : literal(text);
    }

    /** Converte um texto do 1.7.10. */
    static MutableComponent of(IChatComponent chat) {
        return MutableComponent.fromChat(chat);
    }

    Style getStyle();

    /** Texto traduzido, sem as marcas de estilo. */
    @Override
    String getString();

    /** O mesmo, com no máximo {@code maxLength} caracteres. */
    default String getString(int maxLength) {
        String all = getString();
        return all.length() <= maxLength ? all : all.substring(0, maxLength);
    }

    /** Texto traduzido com os códigos § de estilo, para desenhar com a fonte do 1.7.10. */
    String getLegacy();

    /** Texto pronto para desenhar, com o estilo de cada letra. */
    FormattedCharSequence getVisualOrderText();

    List<Component> getSiblings();

    MutableComponent copy();

    /** Só o próprio texto, sem estilo e sem os irmãos. */
    MutableComponent plainCopy();

    /** Cada trecho como um texto literal com o estilo já completo. */
    default List<Component> toFlatList() {
        return toFlatList(Style.EMPTY);
    }

    default List<Component> toFlatList(Style parent) {
        List<Component> out = new ArrayList<>();
        visit((style, text) -> {
            if (!text.isEmpty()) out.add(literal(text).withStyle(style));
            return Optional.empty();
        }, parent);
        return out;
    }

    default boolean contains(Component other) {
        if (equals(other)) return true;
        List<Component> all = toFlatList(), wanted = other.toFlatList(getStyle());
        return Collections.indexOfSubList(all, wanted) != -1;
    }

    /** Para o chat. A tradução é feita pelo cliente que receber. */
    IChatComponent toChat();

    /** Textos em JSON. Os registros são pedidos só para combinar com o jogo moderno. */
    final class Serializer {

        private Serializer() {}

        public static MutableComponent fromJsonLenient(String json) {
            return fromJsonLenient(json, null);
        }

        // O conversor tira o argumento dos registros, que aqui são globais; as formas com ele ficam para quem o passa.

        public static String toJson(Component text) {
            return toJson(text, null);
        }

        public static MutableComponent fromJson(String json) {
            return fromJson(json, null);
        }

        public static MutableComponent fromJson(JsonElement json) {
            return fromJson(json, null);
        }

        public static String toJson(Component text, HolderLookup.Provider registries) {
            return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, text)
                .getOrThrow(JsonParseException::new)
                .toString();
        }

        /** @return {@code null} se o JSON for {@code null} */
        public static MutableComponent fromJson(String json, HolderLookup.Provider registries) {
            return fromJson(new JsonParser().parse(json), registries);
        }

        public static MutableComponent fromJson(JsonElement json, HolderLookup.Provider registries) {
            return json == null || json.isJsonNull() ? null
                : (MutableComponent) ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, json)
                    .getOrThrow(JsonParseException::new);
        }

        public static MutableComponent fromJsonLenient(String json, HolderLookup.Provider registries) {
            JsonReader reader = new JsonReader(new StringReader(json));
            reader.setLenient(true);
            return fromJson(new JsonParser().parse(reader), registries);
        }
    }
}
