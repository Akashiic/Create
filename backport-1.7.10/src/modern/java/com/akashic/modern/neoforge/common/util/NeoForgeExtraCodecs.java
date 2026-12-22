package com.akashic.modern.neoforge.common.util;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public final class NeoForgeExtraCodecs {

    private NeoForgeExtraCodecs() {}

    /** Campo opcional na leitura, mas sempre escrito, mesmo quando tem o valor padrão. */
    public static <T> MapCodec<T> optionalFieldAlwaysWrite(Codec<T> codec, String name, T fallback) {
        return codec.optionalFieldOf(name)
            .xmap(value -> value.orElse(fallback), Optional::of);
    }
}
