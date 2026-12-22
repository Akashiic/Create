package com.akashic.modern.server.network;

import java.util.Optional;
import java.util.function.Function;

import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

/** Texto escrito por um jogador e, se o servidor filtra palavras, a versão filtrada. O 1.7.10 não filtra. */
public record Filterable<T>(T raw, Optional<T> filtered) {

    public static <T> Codec<Filterable<T>> codec(Codec<T> codec) {
        Codec<Filterable<T>> full = RecordCodecBuilder.create(
            i -> i.group(
                codec.fieldOf("raw")
                    .forGetter(Filterable::raw),
                codec.optionalFieldOf("filtered")
                    .forGetter(Filterable::filtered))
                .apply(i, Filterable::new));
        return Codec.withAlternative(full, codec, Filterable::passThrough);
    }

    public static <B extends ByteBuf, T> StreamCodec<B, Filterable<T>> streamCodec(StreamCodec<B, T> codec) {
        return StreamCodec
            .composite(codec, Filterable::raw, ByteBufCodecs.optional(codec), Filterable::filtered, Filterable::new);
    }

    public static <T> Filterable<T> passThrough(T value) {
        return new Filterable<>(value, Optional.empty());
    }

    public T get(boolean filter) {
        return filter ? filtered.orElse(raw) : raw;
    }

    public <U> Filterable<U> map(Function<T, U> change) {
        return new Filterable<>(change.apply(raw), filtered.map(change));
    }
}
