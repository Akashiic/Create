package com.akashic.modern.world.item.component;

import java.util.function.Consumer;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.nbt.NbtCodec;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;

/** NBT livre guardado num item. O conteúdo não muda: cada leitura devolve uma cópia. */
public final class CustomData {

    public static final CustomData EMPTY = new CustomData(new NBTTagCompound());

    public static final Codec<CustomData> CODEC = NbtCodec
        .of(tag -> tag instanceof NBTTagCompound c ? of(c) : null, CustomData::copyTag);
    public static final StreamCodec<ByteBuf, CustomData> STREAM_CODEC = ByteBufCodecs.COMPOUND_TAG
        .map(CustomData::of, CustomData::copyTag);

    private final NBTTagCompound tag;

    private CustomData(NBTTagCompound tag) {
        this.tag = tag;
    }

    public static CustomData of(NBTTagCompound tag) {
        return tag == null || tag.hasNoTags() ? EMPTY : new CustomData((NBTTagCompound) tag.copy());
    }

    public static void set(DataComponentType<CustomData> type, ItemStack stack, NBTTagCompound tag) {
        stack.set(type, tag.hasNoTags() ? null : of(tag));
    }

    public static void update(DataComponentType<CustomData> type, ItemStack stack, Consumer<NBTTagCompound> change) {
        NBTTagCompound tag = stack.getOrDefault(type, EMPTY)
            .copyTag();
        change.accept(tag);
        set(type, stack, tag);
    }

    public CustomData update(Consumer<NBTTagCompound> change) {
        NBTTagCompound copy = copyTag();
        change.accept(copy);
        return of(copy);
    }

    public NBTTagCompound copyTag() {
        return (NBTTagCompound) tag.copy();
    }

    /** O NBT guardado, sem copiar. Só leia. */
    public NBTTagCompound getUnsafe() {
        return tag;
    }

    public boolean contains(String key) {
        return tag.hasKey(key);
    }

    public boolean isEmpty() {
        return tag.hasNoTags();
    }

    public int size() {
        return tag.getAllKeys()
            .size();
    }

    /**
     * Aplica os dados a um bloco já colocado, por cima dos que ele tem.
     *
     * @return se algo mudou
     */
    public boolean loadInto(TileEntity blockEntity) {
        NBTTagCompound before = new NBTTagCompound();
        blockEntity.writeToNBT(before);
        NBTTagCompound after = (NBTTagCompound) before.copy();
        for (String key : tag.getAllKeys()) after.setTag(
            key,
            tag.getTag(key)
                .copy());
        // O lugar e o tipo são os do bloco colocado, e não os do bloco que gerou o item.
        after.setString("id", before.getString("id"));
        BlockPos pos = new BlockPos(blockEntity.xCoord, blockEntity.yCoord, blockEntity.zCoord);
        after.setInteger("x", pos.getX());
        after.setInteger("y", pos.getY());
        after.setInteger("z", pos.getZ());
        if (after.equals(before)) return false;
        blockEntity.readFromNBT(after);
        blockEntity.markDirty();
        return true;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CustomData d && d.tag.equals(tag);
    }

    @Override
    public int hashCode() {
        return tag.hashCode();
    }

    @Override
    public String toString() {
        return tag.toString();
    }
}
