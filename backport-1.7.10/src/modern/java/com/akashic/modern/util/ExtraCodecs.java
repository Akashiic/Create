package com.akashic.modern.util;

import java.util.function.Function;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

public final class ExtraCodecs {

    public static final Codec<Integer> NON_NEGATIVE_INT = intRange(0, Integer.MAX_VALUE);
    public static final Codec<Integer> POSITIVE_INT = intRange(1, Integer.MAX_VALUE);
    public static final Codec<Float> POSITIVE_FLOAT = Codec.FLOAT
        .validate(v -> v > 0 ? DataResult.success(v) : DataResult.error(() -> "Deve ser positivo: " + v));
    public static final Codec<Vector3f> VECTOR3F = Codec.FLOAT.listOf(3, 3)
        .xmap(v -> new Vector3f(v.get(0), v.get(1), v.get(2)), v -> java.util.List.of(v.x, v.y, v.z));
    public static final Codec<Quaternionf> QUATERNIONF = Codec.FLOAT.listOf(4, 4)
        .xmap(
            v -> new Quaternionf(v.get(0), v.get(1), v.get(2), v.get(3)).normalize(),
            v -> java.util.List.of(v.x, v.y, v.z, v.w));
    public static final Codec<String> NON_EMPTY_STRING = Codec.STRING
        .validate(v -> v.isEmpty() ? DataResult.error(() -> "Texto vazio") : DataResult.success(v));

    private ExtraCodecs() {}

    public static Codec<Integer> intRange(int min, int max) {
        return Codec.INT.validate(
            v -> v >= min && v <= max ? DataResult.success(v)
                : DataResult.error(() -> "Fora do intervalo [" + min + ", " + max + "]: " + v));
    }

    public static <T, K> Codec<T> idResolverCodec(Codec<K> keys, Function<K, T> byKey, Function<T, K> toKey) {
        return keys.flatXmap(k -> {
            T value = byKey.apply(k);
            return value == null ? DataResult.error(() -> "Nome desconhecido: " + k) : DataResult.success(value);
        }, v -> {
            K key = toKey.apply(v);
            return key == null ? DataResult.error(() -> "Sem nome: " + v) : DataResult.success(key);
        });
    }
}
