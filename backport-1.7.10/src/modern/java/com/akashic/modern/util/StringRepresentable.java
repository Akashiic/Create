package com.akashic.modern.util;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

public interface StringRepresentable {

    String getSerializedName();

    static <E extends Enum<E> & StringRepresentable> EnumCodec<E> fromEnum(Supplier<E[]> values) {
        return new EnumCodec<>(values.get());
    }

    static <T extends StringRepresentable> Codec<T> fromValues(Supplier<T[]> values) {
        return byName(values.get());
    }

    private static <T extends StringRepresentable> Codec<T> byName(T[] values) {
        Map<String, T> names = new HashMap<>();
        for (T v : values) names.put(v.getSerializedName(), v);
        return ExtraCodecs.idResolverCodec(Codec.STRING, names::get, StringRepresentable::getSerializedName);
    }

    /** Codec pelo nome, que também serve para procurar um valor. */
    final class EnumCodec<E extends Enum<E> & StringRepresentable> implements Codec<E> {

        private final Map<String, E> names = new HashMap<>();
        private final Codec<E> codec;

        EnumCodec(E[] values) {
            for (E v : values) names.put(v.getSerializedName(), v);
            codec = StringRepresentable.byName(values);
        }

        public E byName(String name) {
            return names.get(name);
        }

        public E byName(String name, E fallback) {
            return names.getOrDefault(name, fallback);
        }

        @Override
        public <T> DataResult<Pair<E, T>> decode(DynamicOps<T> ops, T input) {
            return codec.decode(ops, input);
        }

        @Override
        public <T> DataResult<T> encode(E input, DynamicOps<T> ops, T prefix) {
            return codec.encode(input, ops, prefix);
        }
    }
}
