package com.akashic.modern.nbt;

import net.minecraft.nbt.NBTSizeTracker;

/** Limite de tamanho na leitura de NBT que veio de fora. */
public class NbtAccounter extends NBTSizeTracker {

    private NbtAccounter(long maxBytes) {
        super(maxBytes);
    }

    public static NbtAccounter create(long maxBytes) {
        return new NbtAccounter(maxBytes);
    }

    public static NbtAccounter unlimitedHeap() {
        return new NbtAccounter(Long.MAX_VALUE);
    }
}
