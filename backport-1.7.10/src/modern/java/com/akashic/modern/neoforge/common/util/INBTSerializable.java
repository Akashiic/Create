package com.akashic.modern.neoforge.common.util;

import net.minecraft.nbt.NBTBase;

import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.RegistryAccess;

/**
 * Objeto que sabe se gravar. No 1.7.10 os registros são os mesmos para todos os mundos e o conversor tira esse
 * argumento de quase todo o código, então cada operação tem duas formas. Quem implementa escreve uma de cada par.
 */
public interface INBTSerializable<T extends NBTBase> {

    default T serializeNBT() {
        return serializeNBT(RegistryAccess.GLOBAL);
    }

    default void deserializeNBT(T tag) {
        deserializeNBT(RegistryAccess.GLOBAL, tag);
    }

    default T serializeNBT(HolderLookup.Provider provider) {
        return serializeNBT();
    }

    default void deserializeNBT(HolderLookup.Provider provider, T tag) {
        deserializeNBT(tag);
    }
}
