package com.akashic.modern.network.syncher;

import java.util.Optional;
import java.util.UUID;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.UUIDUtil;
import com.akashic.modern.ext.ItemStackExt;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.ComponentSerialization;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;

/** Os formatos que o jogo moderno já traz. */
public final class EntityDataSerializers {

    public static final EntityDataSerializer<Byte> BYTE = EntityDataSerializer.forValueType(ByteBufCodecs.BYTE);
    public static final EntityDataSerializer<Integer> INT = EntityDataSerializer.forValueType(ByteBufCodecs.VAR_INT);
    public static final EntityDataSerializer<Long> LONG = EntityDataSerializer.forValueType(ByteBufCodecs.VAR_LONG);
    public static final EntityDataSerializer<Float> FLOAT = EntityDataSerializer.forValueType(ByteBufCodecs.FLOAT);
    public static final EntityDataSerializer<String> STRING = EntityDataSerializer
        .forValueType(ByteBufCodecs.stringUtf8(32767));
    public static final EntityDataSerializer<Boolean> BOOLEAN = EntityDataSerializer.forValueType(ByteBufCodecs.BOOL);
    public static final EntityDataSerializer<Component> COMPONENT = EntityDataSerializer
        .forValueType(ComponentSerialization.TRUSTED_STREAM_CODEC);
    public static final EntityDataSerializer<Optional<Component>> OPTIONAL_COMPONENT = optional(
        ComponentSerialization.TRUSTED_STREAM_CODEC);
    public static final EntityDataSerializer<BlockPos> BLOCK_POS = EntityDataSerializer
        .forValueType(BlockPos.STREAM_CODEC);
    public static final EntityDataSerializer<Optional<BlockPos>> OPTIONAL_BLOCK_POS = optional(BlockPos.STREAM_CODEC);
    public static final EntityDataSerializer<Direction> DIRECTION = EntityDataSerializer
        .forValueType(Direction.STREAM_CODEC);
    public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID = optional(UUIDUtil.STREAM_CODEC);
    public static final EntityDataSerializer<ItemStack> ITEM_STACK = new EntityDataSerializer<>() {

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, ItemStack> codec() {
            return ItemStackExt.OPTIONAL_STREAM_CODEC;
        }

        @Override
        public ItemStack copy(ItemStack stack) {
            return stack.copy();
        }
    };
    public static final EntityDataSerializer<NBTTagCompound> COMPOUND_TAG = new EntityDataSerializer<>() {

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, NBTTagCompound> codec() {
            return ByteBufCodecs.TRUSTED_COMPOUND_TAG;
        }

        @Override
        public NBTTagCompound copy(NBTTagCompound tag) {
            return (NBTTagCompound) tag.copy();
        }
    };

    private EntityDataSerializers() {}

    private static <B extends io.netty.buffer.ByteBuf, T> EntityDataSerializer<Optional<T>> optional(
        StreamCodec<B, T> codec) {
        @SuppressWarnings("unchecked")
        StreamCodec<RegistryFriendlyByteBuf, T> known = (StreamCodec<RegistryFriendlyByteBuf, T>) codec;
        return EntityDataSerializer.forValueType(ByteBufCodecs.optional(known));
    }
}
