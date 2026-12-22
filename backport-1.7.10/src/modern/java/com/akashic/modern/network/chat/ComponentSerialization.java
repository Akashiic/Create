package com.akashic.modern.network.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.ext.ItemStackExt;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Textos em JSON, em NBT e na rede, no formato do jogo moderno. */
public final class ComponentSerialization {

    private static final Codec<ClickEvent> CLICK_EVENT = RecordCodecBuilder.create(
        i -> i.group(
            named(ClickEvent.Action::byName, ClickEvent.Action::getSerializedName).fieldOf("action")
                .forGetter(ClickEvent::action),
            Codec.STRING.fieldOf("value")
                .forGetter(ClickEvent::value))
            .apply(i, ClickEvent::new));

    private static final Codec<ResourceLocation> FONT = Codec.STRING
        .xmap(ResourceLocation::new, ResourceLocation::toString);

    public static final Codec<Component> CODEC = Codec.recursive("Component", ComponentSerialization::create);

    public static final StreamCodec<RegistryFriendlyByteBuf, Component> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC)
        .cast();
    public static final StreamCodec<RegistryFriendlyByteBuf, Optional<Component>> OPTIONAL_STREAM_CODEC = ByteBufCodecs
        .optional(STREAM_CODEC);
    public static final StreamCodec<RegistryFriendlyByteBuf, Component> TRUSTED_STREAM_CODEC = STREAM_CODEC;

    /** O mesmo formato, escrito como JSON dentro de um campo de texto só. */
    public static final Codec<Component> FLAT_CODEC = Codec.STRING.comapFlatMap(json -> {
        try {
            return CODEC.parse(JsonOps.INSTANCE, new JsonParser().parse(json));
        } catch (JsonParseException e) {
            return DataResult.error(() -> "Texto inválido: " + json);
        }
    },
        c -> CODEC.encodeStart(JsonOps.INSTANCE, c)
            .getOrThrow()
            .toString());

    private ComponentSerialization() {}

    private static <T> Codec<T> named(Function<String, T> byName, Function<T, String> name) {
        return Codec.STRING.comapFlatMap(s -> {
            T value = byName.apply(s);
            return value == null ? DataResult.error(() -> "Valor desconhecido: " + s) : DataResult.success(value);
        }, name);
    }

    private static Codec<Component> create(Codec<Component> self) {
        Codec<Component> full = RecordCodecBuilder.create(
            i -> i.group(
                contents(self).forGetter(c -> ((MutableComponent) c).contents()),
                self.listOf()
                    .optionalFieldOf("extra", List.of())
                    .forGetter(Component::getSiblings),
                style(self).forGetter(Component::getStyle))
                .apply(i, (contents, extra, style) -> new MutableComponent(contents, new ArrayList<>(extra), style)));

        // Um texto simples é só uma cadeia de letras, e uma lista é o primeiro item com os outros como irmãos.
        return Codec.either(Codec.either(Codec.STRING, self.listOf(1, Integer.MAX_VALUE)), full)
            .xmap(
                e -> e.map(
                    simple -> simple.map(Component::literal, ComponentSerialization::join),
                    Function.identity()),
                c -> c instanceof MutableComponent m && m.contents() instanceof MutableComponent.Literal l
                    && m.getSiblings()
                        .isEmpty()
                    && m.getStyle()
                        .isEmpty() ? Either.left(Either.left(l.text())) : Either.right(c));
    }

    private static Component join(List<Component> parts) {
        MutableComponent out = parts.get(0)
            .copy();
        parts.subList(1, parts.size())
            .forEach(out::append);
        return out;
    }

    private static MapCodec<MutableComponent.Contents> contents(Codec<Component> self) {
        // Os números viram texto ao gravar: na tela são iguais.
        Codec<Object> argument = Codec.either(self, Codec.DOUBLE)
            .xmap(
                e -> e.map(ComponentSerialization::simplify, ComponentSerialization::trimmed),
                o -> Either.left(o instanceof Component c ? c : Component.literal(String.valueOf(o))));
        MapCodec<MutableComponent.Literal> literal = Codec.STRING.fieldOf("text")
            .xmap(MutableComponent.Literal::new, MutableComponent.Literal::text);
        MapCodec<MutableComponent.Keybind> keybind = Codec.STRING.fieldOf("keybind")
            .xmap(MutableComponent.Keybind::new, MutableComponent.Keybind::name);
        MapCodec<MutableComponent.Translatable> translatable = RecordCodecBuilder.mapCodec(
            i -> i.group(
                Codec.STRING.fieldOf("translate")
                    .forGetter(MutableComponent.Translatable::key),
                Codec.STRING.optionalFieldOf("fallback")
                    .forGetter(t -> Optional.ofNullable(t.fallback())),
                argument.listOf()
                    .optionalFieldOf("with", List.of())
                    .forGetter(t -> List.of(t.args())))
                .apply(
                    i,
                    (key, fallback, with) -> new MutableComponent.Translatable(
                        key,
                        fallback.orElse(null),
                        with.toArray())));
        return Codec.mapEither(Codec.mapEither(literal, translatable), keybind)
            .xmap(e -> e.map(Either::unwrap, Function.identity()), c -> switch (c) {
                case MutableComponent.Literal l -> Either.left(Either.left(l));
                case MutableComponent.Translatable t -> Either.left(Either.right(t));
                case MutableComponent.Keybind k -> Either.right(k);
            });
    }

    /** Um argumento que era só letras volta a ser letras, para o texto lido ser igual ao gravado. */
    private static Object simplify(Component c) {
        return c instanceof MutableComponent m && m.contents() instanceof MutableComponent.Literal l && m.getSiblings()
            .isEmpty()
            && m.getStyle()
                .isEmpty() ? l.text() : c;
    }

    private static Object trimmed(double number) {
        return number == Math.rint(number) && Math.abs(number) < 1e15 ? (Object) (long) number : (Object) number;
    }

    private static MapCodec<Style> style(Codec<Component> self) {
        return RecordCodecBuilder.mapCodec(
            i -> i.group(
                TextColor.CODEC.optionalFieldOf("color")
                    .forGetter(s -> Optional.ofNullable(s.color())),
                Codec.BOOL.optionalFieldOf("bold")
                    .forGetter(s -> Optional.ofNullable(s.bold())),
                Codec.BOOL.optionalFieldOf("italic")
                    .forGetter(s -> Optional.ofNullable(s.italic())),
                Codec.BOOL.optionalFieldOf("underlined")
                    .forGetter(s -> Optional.ofNullable(s.underlined())),
                Codec.BOOL.optionalFieldOf("strikethrough")
                    .forGetter(s -> Optional.ofNullable(s.strikethrough())),
                Codec.BOOL.optionalFieldOf("obfuscated")
                    .forGetter(s -> Optional.ofNullable(s.obfuscated())),
                CLICK_EVENT.optionalFieldOf("clickEvent")
                    .forGetter(s -> Optional.ofNullable(s.clickEvent())),
                hoverEvent(self).optionalFieldOf("hoverEvent")
                    .forGetter(s -> Optional.ofNullable(s.hoverEvent())),
                Codec.STRING.optionalFieldOf("insertion")
                    .forGetter(s -> Optional.ofNullable(s.insertion())),
                FONT.optionalFieldOf("font")
                    .forGetter(s -> Optional.ofNullable(s.font())))
                .apply(
                    i,
                    (color, bold, italic, underlined, strikethrough, obfuscated, click, hover, insertion,
                        font) -> new Style(
                            color.orElse(null),
                            bold.orElse(null),
                            italic.orElse(null),
                            underlined.orElse(null),
                            strikethrough.orElse(null),
                            obfuscated.orElse(null),
                            click.orElse(null),
                            hover.orElse(null),
                            insertion.orElse(null),
                            font.orElse(null))));
    }

    private static Codec<HoverEvent> hoverEvent(Codec<Component> self) {
        Codec<HoverEvent> text = action(HoverEvent.Action.SHOW_TEXT, self);
        Codec<HoverEvent> item = action(
            HoverEvent.Action.SHOW_ITEM,
            ItemStackExt.CODEC.xmap(HoverEvent.ItemStackInfo::new, HoverEvent.ItemStackInfo::getItemStack));
        return Codec.either(text, item)
            .xmap(
                Either::unwrap,
                h -> h.getAction() == HoverEvent.Action.SHOW_TEXT ? Either.left(h) : Either.right(h));
    }

    private static <T> Codec<HoverEvent> action(HoverEvent.Action<T> action, Codec<T> contents) {
        return RecordCodecBuilder.create(
            i -> i.group(
                named(name -> name.equals(action.getSerializedName()) ? action : null, a -> action.getSerializedName())
                    .fieldOf("action")
                    .forGetter(h -> action),
                contents.fieldOf("contents")
                    .forGetter(h -> h.getValue(action)))
                .apply(i, HoverEvent::new));
    }
}
