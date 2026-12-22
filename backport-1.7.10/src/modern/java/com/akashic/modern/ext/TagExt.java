package com.akashic.modern.ext;

import net.minecraft.nbt.NBTBase;

/** Métodos e constantes do jogo moderno acrescentados a {@link NBTBase}. */
public interface TagExt {

    byte TAG_END = 0;
    byte TAG_BYTE = 1;
    byte TAG_SHORT = 2;
    byte TAG_INT = 3;
    byte TAG_LONG = 4;
    byte TAG_FLOAT = 5;
    byte TAG_DOUBLE = 6;
    byte TAG_BYTE_ARRAY = 7;
    byte TAG_STRING = 8;
    byte TAG_LIST = 9;
    byte TAG_COMPOUND = 10;
    byte TAG_INT_ARRAY = 11;
    byte TAG_ANY_NUMERIC = 99;

    /** Texto do valor, sem as aspas que {@code toString} põe. */
    default String getAsString() {
        return this instanceof net.minecraft.nbt.NBTTagString s ? s.func_150285_a_() : toString();
    }
}
