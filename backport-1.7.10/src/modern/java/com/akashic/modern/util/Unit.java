package com.akashic.modern.util;

import com.mojang.serialization.Codec;

/** Valor único, usado quando só importa se um dado existe. */
public enum Unit {
    INSTANCE;

    public static final Codec<Unit> CODEC = Codec.unit(INSTANCE);
}
