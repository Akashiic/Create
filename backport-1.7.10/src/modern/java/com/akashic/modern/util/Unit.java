package com.akashic.modern.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

/** Valor único, usado quando só importa se um dado existe. */
public enum Unit {
    INSTANCE;

    /** Sem Codec.unit, que não existe na versão desta biblioteca que o FalsePatternLib carrega. */
    public static final Codec<Unit> CODEC = MapCodec.unit(INSTANCE)
        .codec();
}
