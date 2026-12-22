package com.akashic.modern.resources;

import com.mojang.serialization.DynamicOps;

/** No jogo moderno leva os registros até os codecs. Aqui eles são globais, então serve o próprio formato. */
public final class RegistryOps {

    private RegistryOps() {}

    public static <T> DynamicOps<T> create(DynamicOps<T> format) {
        return format;
    }
}
