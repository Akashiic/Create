package com.akashic.modern.nbt;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;

import com.akashic.modern.ext.ListAccess;

/** Limite de tamanho na leitura de NBT que veio de fora. */
public class NbtAccounter extends NBTSizeTracker {

    private long usage;

    private NbtAccounter(long maxBytes) {
        super(maxBytes);
    }

    public static NbtAccounter create(long maxBytes) {
        return new NbtAccounter(maxBytes);
    }

    public static NbtAccounter unlimitedHeap() {
        return new NbtAccounter(Long.MAX_VALUE);
    }

    /** Soma o tamanho de um NBT já lido. */
    public void measure(NBTBase tag) {
        usage += size(tag);
    }

    public long getUsage() {
        return usage;
    }

    /**
     * Memória que o jogo moderno conta para este NBT. A conta do 1.7.10 é outra e dá menos, e os limites do Create foram
     * escolhidos para a moderna.
     */
    private static long size(NBTBase tag) {
        if (tag instanceof NBTTagCompound compound) {
            long total = 48;
            for (Object key : compound.func_150296_c())
                total += 28 + 2L * ((String) key).length() + 36 + size(compound.getTag((String) key));
            return total;
        }
        if (tag instanceof NBTTagList list) {
            long total = 37;
            for (NBTBase value : ((ListAccess) list).modern$values()) total += 4 + size(value);
            return total;
        }
        if (tag instanceof NBTTagString text) return 36 + 2L * text.func_150285_a_()
            .length();
        if (tag instanceof NBTTagIntArray array) return 24 + 4L * array.func_150302_c().length;
        if (tag instanceof NBTTagByteArray array) return 24 + array.func_150292_c().length;
        if (tag instanceof NBTTagLong || tag instanceof NBTTagDouble) return 16;
        if (tag instanceof NBTTagInt || tag instanceof NBTTagFloat) return 12;
        if (tag instanceof NBTTagShort) return 10;
        return tag instanceof NBTTagByte ? 9 : 8;
    }
}
