package com.akashic.modern.resources;

import com.mojang.serialization.DynamicOps;

/** No jogo moderno, um formato de dados que sabe dos registros. Aqui os registros são globais e ele só repassa. */
public final class RegistryOps {

    private RegistryOps() {}

    public static <T> DynamicOps<T> create(DynamicOps<T> ops) {
        return ops;
    }
}
