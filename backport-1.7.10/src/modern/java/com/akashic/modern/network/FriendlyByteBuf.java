package com.akashic.modern.network;

import java.io.DataInput;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.BitSet;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.IntFunction;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Registry;
import com.akashic.modern.nbt.NbtAccounter;
import com.akashic.modern.network.codec.StreamDecoder;
import com.akashic.modern.network.codec.StreamEncoder;
import com.akashic.modern.resources.ResourceKey;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;

/** Buffer de pacote com as leituras e gravações do jogo moderno. */
public class FriendlyByteBuf extends PacketBuffer {

    /** O mesmo limite do jogo moderno para um NBT recebido pela rede, em bytes. */
    public static final long MAX_NBT_SIZE = 2097152L;

    public FriendlyByteBuf(ByteBuf buffer) {
        super(buffer);
    }

    public int readVarInt() {
        return VarInt.read(this);
    }

    public FriendlyByteBuf writeVarInt(int value) {
        VarInt.write(this, value);
        return this;
    }

    public long readVarLong() {
        return VarLong.read(this);
    }

    public FriendlyByteBuf writeVarLong(long value) {
        VarLong.write(this, value);
        return this;
    }

    public String readUtf() {
        return readUtf(this, Short.MAX_VALUE);
    }

    public String readUtf(int maxLength) {
        return readUtf(this, maxLength);
    }

    public FriendlyByteBuf writeUtf(String value) {
        writeUtf(this, value, Short.MAX_VALUE);
        return this;
    }

    public FriendlyByteBuf writeUtf(String value, int maxLength) {
        writeUtf(this, value, maxLength);
        return this;
    }

    public static String readUtf(ByteBuf buffer, int maxLength) {
        int bytes = VarInt.read(buffer);
        if (bytes < 0 || bytes > maxLength * 3) throw new IllegalArgumentException("Texto grande demais: " + bytes);
        byte[] data = new byte[bytes];
        buffer.readBytes(data);
        String text = new String(data, StandardCharsets.UTF_8);
        if (text.length() > maxLength) throw new IllegalArgumentException("Texto grande demais: " + text.length());
        return text;
    }

    public static void writeUtf(ByteBuf buffer, String value, int maxLength) {
        if (value.length() > maxLength) throw new IllegalArgumentException("Texto grande demais: " + value.length());
        byte[] data = value.getBytes(StandardCharsets.UTF_8);
        VarInt.write(buffer, data.length);
        buffer.writeBytes(data);
    }

    public UUID readUUID() {
        return new UUID(readLong(), readLong());
    }

    public FriendlyByteBuf writeUUID(UUID value) {
        writeLong(value.getMostSignificantBits());
        writeLong(value.getLeastSignificantBits());
        return this;
    }

    public BlockPos readBlockPos() {
        return BlockPos.of(readLong());
    }

    public FriendlyByteBuf writeBlockPos(BlockPos pos) {
        writeLong(pos.asLong());
        return this;
    }

    public ResourceLocation readResourceLocation() {
        return new ResourceLocation(readUtf());
    }

    public FriendlyByteBuf writeResourceLocation(ResourceLocation name) {
        return writeUtf(name.toString());
    }

    public <T> ResourceKey<T> readResourceKey(ResourceKey<? extends Registry<T>> registry) {
        return ResourceKey.create(registry, readResourceLocation());
    }

    public FriendlyByteBuf writeResourceKey(ResourceKey<?> key) {
        return writeResourceLocation(key.location());
    }

    public <T extends Enum<T>> T readEnum(Class<T> type) {
        return type.getEnumConstants()[readVarInt()];
    }

    public FriendlyByteBuf writeEnum(Enum<?> value) {
        return writeVarInt(value.ordinal());
    }

    public byte[] readByteArray() {
        byte[] data = new byte[checkSize(readVarInt(), readableBytes())];
        readBytes(data);
        return data;
    }

    public FriendlyByteBuf writeByteArray(byte[] data) {
        writeVarInt(data.length);
        writeBytes(data);
        return this;
    }

    public int[] readVarIntArray() {
        int[] data = new int[checkSize(readVarInt(), readableBytes())];
        for (int i = 0; i < data.length; i++) data[i] = readVarInt();
        return data;
    }

    public FriendlyByteBuf writeVarIntArray(int[] data) {
        writeVarInt(data.length);
        for (int v : data) writeVarInt(v);
        return this;
    }

    public BitSet readBitSet() {
        long[] words = new long[checkSize(readVarInt(), readableBytes() / 8)];
        for (int i = 0; i < words.length; i++) words[i] = readLong();
        return BitSet.valueOf(words);
    }

    public void writeBitSet(BitSet bits) {
        long[] words = bits.toLongArray();
        writeVarInt(words.length);
        for (long word : words) writeLong(word);
    }

    public NBTTagCompound readNbt() {
        return readNbt(this);
    }

    public FriendlyByteBuf writeNbt(NBTTagCompound tag) {
        writeNbt(this, tag);
        return this;
    }

    /** Só grava {@code NBTTagCompound}: o 1.7.10 não tem como gravar os outros soltos. */
    public FriendlyByteBuf writeNbt(NBTBase tag) {
        return writeNbt((NBTTagCompound) tag);
    }

    /** Lê com outro limite, e deixa nele o tamanho do que foi lido. */
    public NBTTagCompound readNbt(NbtAccounter limit) {
        NBTTagCompound tag = readNbt(this, limit);
        if (tag != null) limit.measure(tag);
        return tag;
    }

    /** Sem compressão e sem o limite de 32 KB do jogo antigo. {@code null} vira um byte zero. */
    public static void writeNbt(ByteBuf buffer, NBTTagCompound tag) {
        if (tag == null) {
            buffer.writeByte(0);
            return;
        }
        try {
            CompressedStreamTools.write(tag, new ByteBufOutputStream(buffer));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static NBTTagCompound readNbt(ByteBuf buffer) {
        return readNbt(buffer, new NBTSizeTracker(MAX_NBT_SIZE * 8));
    }

    private static NBTTagCompound readNbt(ByteBuf buffer, NBTSizeTracker limit) {
        if (buffer.getByte(buffer.readerIndex()) == 0) {
            buffer.readByte();
            return null;
        }
        try {
            return CompressedStreamTools.func_152456_a((DataInput) new ByteBufInputStream(buffer), limit);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public <T, C extends Collection<T>> C readCollection(IntFunction<C> factory,
        StreamDecoder<? super FriendlyByteBuf, T> decoder) {
        int size = readVarInt();
        C result = factory.apply(Math.min(size, 65536));
        for (int i = 0; i < size; i++) result.add(decoder.decode(this));
        return result;
    }

    public <T> void writeCollection(Collection<T> values, StreamEncoder<? super FriendlyByteBuf, T> encoder) {
        writeVarInt(values.size());
        for (T value : values) encoder.encode(this, value);
    }

    public <T> List<T> readList(StreamDecoder<? super FriendlyByteBuf, T> decoder) {
        return readCollection(java.util.ArrayList::new, decoder);
    }

    public <K, V> Map<K, V> readMap(StreamDecoder<? super FriendlyByteBuf, K> keys,
        StreamDecoder<? super FriendlyByteBuf, V> values) {
        int size = readVarInt();
        Map<K, V> result = new HashMap<>();
        for (int i = 0; i < size; i++) result.put(keys.decode(this), values.decode(this));
        return result;
    }

    public <K, V> void writeMap(Map<K, V> map, StreamEncoder<? super FriendlyByteBuf, K> keys,
        StreamEncoder<? super FriendlyByteBuf, V> values) {
        writeVarInt(map.size());
        map.forEach((k, v) -> {
            keys.encode(this, k);
            values.encode(this, v);
        });
    }

    public <T> Optional<T> readOptional(StreamDecoder<? super FriendlyByteBuf, T> decoder) {
        return readBoolean() ? Optional.of(decoder.decode(this)) : Optional.empty();
    }

    public <T> void writeOptional(Optional<T> value, StreamEncoder<? super FriendlyByteBuf, T> encoder) {
        writeBoolean(value.isPresent());
        value.ifPresent(v -> encoder.encode(this, v));
    }

    public static <T, B extends ByteBuf> T readNullable(B buffer, StreamDecoder<? super B, T> decoder) {
        return buffer.readBoolean() ? decoder.decode(buffer) : null;
    }

    public static <T, B extends ByteBuf> void writeNullable(B buffer, T value, StreamEncoder<? super B, T> encoder) {
        buffer.writeBoolean(value != null);
        if (value != null) encoder.encode(buffer, value);
    }

    private static int checkSize(int size, int available) {
        if (size < 0 || size > available) throw new IllegalArgumentException("Tamanho inválido no pacote: " + size);
        return size;
    }

    /** Escreve um valor no formato que o codec dá a ele em NBT. */
    public <T> FriendlyByteBuf writeWithCodec(DynamicOps<NBTBase> format, Codec<T> codec, T value) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag(
            "v",
            codec.encodeStart(format, value)
                .getOrThrow(problem -> new EncoderException("Não deu para escrever " + value + ": " + problem)));
        return writeNbt(tag);
    }

    /** Lê o que {@link #writeWithCodec} escreveu. */
    public <T> T readWithCodecTrusted(DynamicOps<NBTBase> format, Codec<T> codec) {
        return codec.parse(format, readNbt().getTag("v"))
            .getOrThrow(problem -> new DecoderException("Não deu para ler: " + problem));
    }
}
