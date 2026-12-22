package com.akashic.modern.network.codec;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.IdMap;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.FriendlyByteBuf;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.VarInt;
import com.akashic.modern.network.VarLong;
import com.akashic.modern.resources.ResourceKey;
import com.mojang.datafixers.util.Either;

import io.netty.buffer.ByteBuf;

public interface ByteBufCodecs {

    StreamCodec<ByteBuf, Boolean> BOOL = StreamCodec.of(ByteBuf::writeBoolean, ByteBuf::readBoolean);
    StreamCodec<ByteBuf, Byte> BYTE = StreamCodec.of((b, v) -> b.writeByte(v), ByteBuf::readByte);
    StreamCodec<ByteBuf, Short> SHORT = StreamCodec.of((b, v) -> b.writeShort(v), ByteBuf::readShort);
    StreamCodec<ByteBuf, Integer> INT = StreamCodec.of(ByteBuf::writeInt, ByteBuf::readInt);
    StreamCodec<ByteBuf, Integer> VAR_INT = StreamCodec.of(VarInt::write, VarInt::read);
    StreamCodec<ByteBuf, Long> VAR_LONG = StreamCodec.of(VarLong::write, VarLong::read);
    StreamCodec<ByteBuf, Float> FLOAT = StreamCodec.of(ByteBuf::writeFloat, ByteBuf::readFloat);
    StreamCodec<ByteBuf, Double> DOUBLE = StreamCodec.of(ByteBuf::writeDouble, ByteBuf::readDouble);
    StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = byteArray(Integer.MAX_VALUE);
    StreamCodec<ByteBuf, String> STRING_UTF8 = stringUtf8(Short.MAX_VALUE);
    StreamCodec<ByteBuf, NBTTagCompound> COMPOUND_TAG = StreamCodec
        .of(FriendlyByteBuf::writeNbt, FriendlyByteBuf::readNbt);
    StreamCodec<ByteBuf, NBTTagCompound> TRUSTED_COMPOUND_TAG = COMPOUND_TAG;
    StreamCodec<ByteBuf, Vector3f> VECTOR3F = StreamCodec.of((b, v) -> {
        b.writeFloat(v.x);
        b.writeFloat(v.y);
        b.writeFloat(v.z);
    }, b -> new Vector3f(b.readFloat(), b.readFloat(), b.readFloat()));
    StreamCodec<ByteBuf, Quaternionf> QUATERNIONF = StreamCodec.of((b, v) -> {
        b.writeFloat(v.x);
        b.writeFloat(v.y);
        b.writeFloat(v.z);
        b.writeFloat(v.w);
    }, b -> new Quaternionf(b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat()));

    static StreamCodec<ByteBuf, byte[]> byteArray(int maxSize) {
        return StreamCodec.of((buffer, value) -> {
            if (value.length > maxSize) throw new IllegalArgumentException("Dados grandes demais: " + value.length);
            VarInt.write(buffer, value.length);
            buffer.writeBytes(value);
        }, buffer -> {
            int size = VarInt.read(buffer);
            if (size < 0 || size > maxSize || size > buffer.readableBytes())
                throw new IllegalArgumentException("Tamanho inválido no pacote: " + size);
            byte[] data = new byte[size];
            buffer.readBytes(data);
            return data;
        });
    }

    static StreamCodec<ByteBuf, String> stringUtf8(int maxLength) {
        return StreamCodec.of(
            (buffer, value) -> FriendlyByteBuf.writeUtf(buffer, value, maxLength),
            buffer -> FriendlyByteBuf.readUtf(buffer, maxLength));
    }

    static <B extends ByteBuf, V> StreamCodec<B, Optional<V>> optional(StreamCodec<B, V> codec) {
        return StreamCodec.of((buffer, value) -> {
            buffer.writeBoolean(value.isPresent());
            if (value.isPresent()) codec.encode(buffer, value.get());
        }, buffer -> buffer.readBoolean() ? Optional.of(codec.decode(buffer)) : Optional.empty());
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(IntFunction<C> factory,
        StreamCodec<? super B, V> codec) {
        return collection(factory, codec, Integer.MAX_VALUE);
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(IntFunction<C> factory,
        StreamCodec<? super B, V> codec, int maxSize) {
        return StreamCodec.of((buffer, values) -> {
            writeCount(buffer, values.size(), maxSize);
            for (V value : values) codec.encode(buffer, value);
        }, buffer -> {
            int size = readCount(buffer, maxSize);
            C result = factory.apply(Math.min(size, 65536));
            for (int i = 0; i < size; i++) result.add(codec.decode(buffer));
            return result;
        });
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec.CodecOperation<B, V, C> collection(
        IntFunction<C> factory) {
        return codec -> collection(factory, codec);
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
        return codec -> collection(ArrayList::new, codec);
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list(int maxSize) {
        return codec -> collection(ArrayList::new, codec, maxSize);
    }

    static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(IntFunction<? extends M> factory,
        StreamCodec<? super B, K> keys, StreamCodec<? super B, V> values) {
        return map(factory, keys, values, Integer.MAX_VALUE);
    }

    static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(IntFunction<? extends M> factory,
        StreamCodec<? super B, K> keys, StreamCodec<? super B, V> values, int maxSize) {
        return StreamCodec.of((buffer, map) -> {
            writeCount(buffer, map.size(), maxSize);
            map.forEach((k, v) -> {
                keys.encode(buffer, k);
                values.encode(buffer, v);
            });
        }, buffer -> {
            int size = readCount(buffer, maxSize);
            M result = factory.apply(Math.min(size, 65536));
            for (int i = 0; i < size; i++) result.put(keys.decode(buffer), values.decode(buffer));
            return result;
        });
    }

    static <B extends ByteBuf, L, R> StreamCodec<B, Either<L, R>> either(StreamCodec<? super B, L> left,
        StreamCodec<? super B, R> right) {
        return StreamCodec.of(
            (buffer, value) -> value.ifLeft(l -> {
                buffer.writeBoolean(true);
                left.encode(buffer, l);
            })
                .ifRight(r -> {
                    buffer.writeBoolean(false);
                    right.encode(buffer, r);
                }),
            buffer -> buffer.readBoolean() ? Either.left(left.decode(buffer)) : Either.right(right.decode(buffer)));
    }

    static <T> StreamCodec<ByteBuf, T> idMapper(IntFunction<T> byId, ToIntFunction<T> toId) {
        return StreamCodec
            .of((buffer, value) -> VarInt.write(buffer, toId.applyAsInt(value)), buffer -> byId.apply(VarInt.read(buffer)));
    }

    static <T> StreamCodec<ByteBuf, T> idMapper(IdMap<T> map) {
        return idMapper(map::byIdOrThrow, map::getIdOrThrow);
    }

    /**
     * Um objeto de um registro. O jogo moderno acerta os números dos registros quando alguém entra no servidor; o 1.7.10
     * só faz isso com os dele. Nos outros o número muda se um dos lados tiver um mod a mais, então vai o nome.
     */
    static <T> StreamCodec<RegistryFriendlyByteBuf, T> registry(ResourceKey<? extends Registry<T>> key) {
        boolean numbered = Registries.BLOCK.equals(key) || Registries.ITEM.equals(key)
            || Registries.FLUID.equals(key)
            || Registries.MOB_EFFECT.equals(key)
            || Registries.ENCHANTMENT.equals(key);
        return numbered ? idMapper(
            id -> BuiltInRegistries.get(key)
                .byIdOrThrow(id),
            value -> BuiltInRegistries.get(key)
                .getIdOrThrow(value)).cast() : named(key);
    }

    private static <T> StreamCodec<RegistryFriendlyByteBuf, T> named(ResourceKey<? extends Registry<T>> key) {
        return StreamCodec.of((buffer, value) -> {
            ResourceLocation name = BuiltInRegistries.get(key)
                .getKey(value);
            if (name == null) throw new IllegalArgumentException(value + " não está no registro " + key.location());
            buffer.writeResourceLocation(name);
        }, buffer -> {
            ResourceLocation name = buffer.readResourceLocation();
            T value = BuiltInRegistries.get(key)
                .get(name);
            if (value == null) throw new IllegalArgumentException(name + " não existe em " + key.location());
            return value;
        });
    }

    static <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holderRegistry(ResourceKey<? extends Registry<T>> key) {
        return registry(key).map(value -> BuiltInRegistries.get(key)
            .wrapAsHolder(value), Holder::value);
    }

    /** Usa no pacote o mesmo formato do NBT salvo em disco. */
    static <T> StreamCodec<ByteBuf, T> fromCodec(com.mojang.serialization.Codec<T> codec) {
        Function<net.minecraft.nbt.NBTBase, T> read = tag -> codec.parse(com.akashic.modern.nbt.NbtOps.INSTANCE, tag)
            .getOrThrow();
        return COMPOUND_TAG.map(tag -> read.apply(tag.getTag("v")), value -> {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setTag(
                "v",
                codec.encodeStart(com.akashic.modern.nbt.NbtOps.INSTANCE, value)
                    .getOrThrow());
            return tag;
        });
    }

    private static int readCount(ByteBuf buffer, int max) {
        int size = VarInt.read(buffer);
        if (size < 0 || size > max) throw new IllegalArgumentException("Quantidade inválida no pacote: " + size);
        return size;
    }

    private static void writeCount(ByteBuf buffer, int size, int max) {
        if (size > max) throw new IllegalArgumentException("Itens demais para o pacote: " + size + " > " + max);
        VarInt.write(buffer, size);
    }
}
