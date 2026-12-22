package com.akashic.modern.network.chat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import net.minecraft.util.EnumChatFormatting;

import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

/** Formato salvo dos textos: um texto puro, uma lista ou um objeto com {@code text} ou {@code translate}. */
public final class ComponentSerialization {

    private static final Codec<Integer> COLOR = Codec.STRING.comapFlatMap(text -> {
        if (text.startsWith("#")) try {
            return DataResult.success(Integer.parseInt(text.substring(1), 16));
        } catch (NumberFormatException e) {
            return DataResult.error(() -> "Cor inválida: " + text);
        }
        EnumChatFormatting format = EnumChatFormatting.getValueByName(text);
        return format == null || !format.isColor() ? DataResult.error(() -> "Cor inválida: " + text)
            : DataResult.success(
                Style.EMPTY.withColor(format)
                    .color());
    }, rgb -> String.format("#%06X", rgb));

    private static final Codec<MutableComponent> OBJECT = Codec.recursive("text", self -> {
        // O próprio codec completo, que só existe depois deste.
        Codec<Component> any = Codec.lazyInitialized(() -> ComponentSerialization.CODEC);
        return RecordCodecBuilder.create(
            i -> i.group(
                Codec.STRING.optionalFieldOf("text")
                    .forGetter(c -> c.contents() instanceof MutableComponent.Literal l ? Optional.of(l.text()) : Optional.empty()),
                Codec.STRING.optionalFieldOf("translate")
                    .forGetter(c -> Optional.ofNullable(c.getKey())),
                Codec.STRING.optionalFieldOf("fallback")
                    .forGetter(
                        c -> c.contents() instanceof MutableComponent.Translatable t ? Optional.ofNullable(t.fallback())
                            : Optional.empty()),
                any.listOf()
                    .optionalFieldOf("with", List.of())
                    .forGetter(ComponentSerialization::arguments),
                any.listOf()
                    .optionalFieldOf("extra", List.of())
                    .forGetter(MutableComponent::getSiblings),
                COLOR.optionalFieldOf("color")
                    .forGetter(
                        c -> Optional.ofNullable(
                            c.getStyle()
                                .color())),
                Codec.BOOL.optionalFieldOf("bold")
                    .forGetter(
                        c -> Optional.ofNullable(
                            c.getStyle()
                                .bold())),
                Codec.BOOL.optionalFieldOf("italic")
                    .forGetter(
                        c -> Optional.ofNullable(
                            c.getStyle()
                                .italic())),
                Codec.BOOL.optionalFieldOf("underlined")
                    .forGetter(
                        c -> Optional.ofNullable(
                            c.getStyle()
                                .underlined())),
                Codec.BOOL.optionalFieldOf("strikethrough")
                    .forGetter(
                        c -> Optional.ofNullable(
                            c.getStyle()
                                .strikethrough())),
                Codec.BOOL.optionalFieldOf("obfuscated")
                    .forGetter(
                        c -> Optional.ofNullable(
                            c.getStyle()
                                .obfuscated())))
                .apply(
                    i,
                    (text, key, fallback, with, extra, color, bold, italic, underlined, strikethrough, obfuscated) -> {
                        MutableComponent c = key.isPresent()
                            ? Component.translatableWithFallback(key.get(), fallback.orElse(null), with.toArray())
                            : Component.literal(text.orElse(""));
                        extra.forEach(c::append);
                        return c.setStyle(
                            new Style(
                                color.orElse(null),
                                bold.orElse(null),
                                italic.orElse(null),
                                underlined.orElse(null),
                                strikethrough.orElse(null),
                                obfuscated.orElse(null)));
                    }));
    });

    public static final Codec<Component> CODEC = Codec
        .either(Codec.STRING, Codec.either(OBJECT, Codec.lazyInitialized(() -> ComponentSerialization.CODEC.listOf())))
        .xmap(
            value -> value.map(
                Component::literal,
                other -> other.map(c -> c, ComponentSerialization::join)),
            c -> {
                MutableComponent m = c instanceof MutableComponent own ? own : Component.literal(c.getLegacy());
                return m.contents() instanceof MutableComponent.Literal l && m.getSiblings()
                    .isEmpty()
                    && m.getStyle()
                        .isEmpty() ? Either.left(l.text()) : Either.right(Either.left(m));
            });

    /** O mesmo formato, escrito como texto JSON dentro de um campo só. */
    public static final Codec<Component> FLAT_CODEC = Codec.STRING.comapFlatMap(
        json -> {
            try {
                return CODEC.parse(JsonOps.INSTANCE, new JsonParser().parse(json));
            } catch (RuntimeException e) {
                return DataResult.error(() -> "Texto inválido: " + json);
            }
        },
        c -> CODEC.encodeStart(JsonOps.INSTANCE, c)
            .getOrThrow()
            .toString());

    public static final StreamCodec<ByteBuf, Component> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    public static final StreamCodec<ByteBuf, Component> TRUSTED_STREAM_CODEC = STREAM_CODEC;
    public static final StreamCodec<ByteBuf, Optional<Component>> OPTIONAL_STREAM_CODEC = ByteBufCodecs
        .optional(STREAM_CODEC);

    private ComponentSerialization() {}

    private static List<Component> arguments(MutableComponent c) {
        if (!(c.contents() instanceof MutableComponent.Translatable t)) return List.of();
        return Arrays.stream(t.args())
            .map(a -> a instanceof Component own ? own : Component.literal(String.valueOf(a)))
            .toList();
    }

    private static Component join(List<Component> parts) {
        if (parts.isEmpty()) return Component.empty();
        MutableComponent first = parts.get(0)
            .copy();
        new ArrayList<>(parts.subList(1, parts.size())).forEach(first::append);
        return first;
    }
}
