package com.akashic.modern.nbt;

import java.util.Optional;
import java.util.UUID;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.UUIDUtil;
import com.akashic.modern.world.level.block.state.BlockState;

public final class NbtUtils {

    private NbtUtils() {}

    public static NBTBase writeBlockPos(BlockPos pos) {
        return new NBTTagIntArray(new int[] { pos.getX(), pos.getY(), pos.getZ() });
    }

    /** Vazio também quando a posição está no formato antigo, com X, Y e Z; o 1.7.10 quebraria ao ler outro tipo. */
    public static Optional<BlockPos> readBlockPos(NBTTagCompound tag, String key) {
        if (!tag.hasKey(key, 11)) return Optional.empty();
        int[] v = tag.getIntArray(key);
        return v.length == 3 ? Optional.of(new BlockPos(v[0], v[1], v[2])) : Optional.empty();
    }

    public static NBTTagCompound writeBlockState(BlockState state) {
        return state.writeNbt();
    }

    public static BlockState readBlockState(NBTTagCompound tag) {
        return BlockState.readNbt(tag);
    }

    /** @param lookup não usado: os blocos do 1.7.10 ficam num registro global */
    public static BlockState readBlockState(Object lookup, NBTTagCompound tag) {
        return BlockState.readNbt(tag);
    }

    public static NBTTagIntArray createUUID(UUID id) {
        return new NBTTagIntArray(UUIDUtil.uuidToIntArray(id));
    }

    public static UUID loadUUID(NBTBase tag) {
        if (!(tag instanceof NBTTagIntArray a) || a.func_150302_c().length != 4)
            throw new IllegalArgumentException("UUID inválido: " + tag);
        return UUIDUtil.uuidFromIntArray(a.func_150302_c());
    }

    public static NBTTagList newIntList(int... values) {
        NBTTagList list = new NBTTagList();
        for (int v : values) list.appendTag(new NBTTagInt(v));
        return list;
    }

    /** Diz se {@code actual} tem tudo o que {@code expected} pede. */
    public static boolean compareNbt(NBTBase expected, NBTBase actual, boolean partialLists) {
        if (expected == actual || expected == null) return true;
        if (actual == null || expected.getId() != actual.getId()) return false;
        if (expected instanceof NBTTagCompound e) {
            for (String key : e.getAllKeys())
                if (!compareNbt(e.getTag(key), ((NBTTagCompound) actual).getTag(key), partialLists)) return false;
            return true;
        }
        if (expected instanceof NBTTagList e && partialLists) {
            NBTTagList a = (NBTTagList) actual;
            if (e.isEmpty()) return a.isEmpty();
            return e.stream()
                .allMatch(
                    x -> a.stream()
                        .anyMatch(y -> compareNbt(x, y, true)));
        }
        return expected.equals(actual);
    }
}
