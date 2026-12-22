package com.akashic.modern.ext;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import com.akashic.modern.nbt.NbtOps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;

/** Métodos do jogo moderno acrescentados a {@link NBTTagCompound}. */
public interface CompoundTagExt {

    private NBTTagCompound tag() {
        return (NBTTagCompound) this;
    }

    default void put(String key, NBTBase value) {
        tag().setTag(key, value);
    }

    default void putByte(String key, byte value) {
        tag().setByte(key, value);
    }

    default void putShort(String key, short value) {
        tag().setShort(key, value);
    }

    default void putInt(String key, int value) {
        tag().setInteger(key, value);
    }

    default void putLong(String key, long value) {
        tag().setLong(key, value);
    }

    default void putFloat(String key, float value) {
        tag().setFloat(key, value);
    }

    default void putDouble(String key, double value) {
        tag().setDouble(key, value);
    }

    default void putString(String key, String value) {
        tag().setString(key, value);
    }

    default void putBoolean(String key, boolean value) {
        tag().setBoolean(key, value);
    }

    default void putByteArray(String key, byte[] value) {
        tag().setByteArray(key, value);
    }

    default void putIntArray(String key, int[] value) {
        tag().setIntArray(key, value);
    }

    default void putUUID(String key, UUID value) {
        long most = value.getMostSignificantBits();
        long least = value.getLeastSignificantBits();
        tag().setIntArray(key, new int[] { (int) (most >> 32), (int) most, (int) (least >> 32), (int) least });
    }

    default UUID getUUID(String key) {
        int[] v = tag().getIntArray(key);
        if (v.length != 4) throw new IllegalArgumentException("UUID inválido em " + key);
        return new UUID((long) v[0] << 32 | v[1] & 0xFFFFFFFFL, (long) v[2] << 32 | v[3] & 0xFFFFFFFFL);
    }

    default boolean hasUUID(String key) {
        return tag().hasKey(key, 11) && tag().getIntArray(key).length == 4;
    }

    default boolean contains(String key) {
        return tag().hasKey(key);
    }

    default boolean contains(String key, int type) {
        return tag().hasKey(key, type);
    }

    default int getInt(String key) {
        return tag().getInteger(key);
    }

    /** Um dado de outro tipo conta como ausente, como no jogo moderno; o getCompoundTag quebraria. */
    default NBTTagCompound getCompound(String key) {
        return tag().hasKey(key, 10) ? tag().getCompoundTag(key) : new NBTTagCompound();
    }

    default NBTTagList getList(String key, int type) {
        return tag().getTagList(key, type);
    }

    default NBTBase get(String key) {
        return tag().getTag(key);
    }

    default void remove(String key) {
        tag().removeTag(key);
    }

    @SuppressWarnings("unchecked")
    default Set<String> getAllKeys() {
        return tag().func_150296_c();
    }

    default boolean isEmpty() {
        return tag().hasNoTags();
    }

    default void putIntArray(String key, List<Integer> value) {
        putIntArray(
            key,
            value.stream()
                .mapToInt(Integer::intValue)
                .toArray());
    }

    /** Copia tudo de {@code other}, juntando os compostos que os dois têm. */
    default NBTTagCompound merge(NBTTagCompound other) {
        NBTTagCompound self = (NBTTagCompound) this;
        for (String key : other.getAllKeys()) {
            NBTBase value = other.getTag(key);
            if (value instanceof NBTTagCompound inner && self.getTag(key) instanceof NBTTagCompound own) own.merge(inner);
            else self.setTag(key, value.copy());
        }
        return self;
    }

    Codec<NBTTagCompound> CODEC = Codec.PASSTHROUGH.comapFlatMap(
        value -> value.convert(NbtOps.INSTANCE)
            .getValue() instanceof NBTTagCompound tag
                // Pode ser a mesma da entrada, e quem lê costuma mudá-la.
                ? DataResult.success((NBTTagCompound) tag.copy())
                : DataResult.error(() -> "Not a compound tag: " + value),
        tag -> new Dynamic<>(NbtOps.INSTANCE, tag.copy()));
}
