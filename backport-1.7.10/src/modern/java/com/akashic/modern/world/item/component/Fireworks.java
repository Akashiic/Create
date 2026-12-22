package com.akashic.modern.world.item.component;

import java.util.List;

import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

public record Fireworks(int flightDuration, List<FireworkExplosion> explosions) {

    public static final Codec<Fireworks> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            Codec.intRange(0, 255)
                .optionalFieldOf("flight_duration", 0)
                .forGetter(Fireworks::flightDuration),
            FireworkExplosion.CODEC.sizeLimitedListOf(256)
                .optionalFieldOf("explosions", List.of())
                .forGetter(Fireworks::explosions))
            .apply(i, Fireworks::new));
    public static final StreamCodec<ByteBuf, Fireworks> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
}
