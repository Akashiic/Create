package com.akashic.modern.core;

import java.util.Arrays;
import java.util.UUID;
import java.util.stream.IntStream;

import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import io.netty.buffer.ByteBuf;

public final class UUIDUtil {

    public static final Codec<UUID> CODEC = Codec.INT_STREAM.comapFlatMap(values -> {
        int[] v = values.limit(5)
            .toArray();
        return v.length == 4 ? DataResult.success(uuidFromIntArray(v))
            : DataResult.error(() -> "UUID com " + v.length + " partes");
    }, id -> IntStream.of(uuidToIntArray(id)));

    public static final Codec<UUID> STRING_CODEC = Codec.STRING.comapFlatMap(text -> {
        try {
            return DataResult.success(UUID.fromString(text));
        } catch (IllegalArgumentException e) {
            return DataResult.error(() -> "UUID inválido: " + text);
        }
    }, UUID::toString);

    public static final StreamCodec<ByteBuf, UUID> STREAM_CODEC = StreamCodec.of((buffer, id) -> {
        buffer.writeLong(id.getMostSignificantBits());
        buffer.writeLong(id.getLeastSignificantBits());
    }, buffer -> new UUID(buffer.readLong(), buffer.readLong()));

    private UUIDUtil() {}

    public static UUID uuidFromIntArray(int[] v) {
        return new UUID((long) v[0] << 32 | v[1] & 0xFFFFFFFFL, (long) v[2] << 32 | v[3] & 0xFFFFFFFFL);
    }

    public static int[] uuidToIntArray(UUID id) {
        long most = id.getMostSignificantBits(), least = id.getLeastSignificantBits();
        return new int[] { (int) (most >> 32), (int) most, (int) (least >> 32), (int) least };
    }
}
