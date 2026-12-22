package com.akashic.modern.world.item.component;

import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

public record Unbreakable(boolean showInTooltip) {

    public static final Codec<Unbreakable> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            Codec.BOOL.optionalFieldOf("show_in_tooltip", true)
                .forGetter(Unbreakable::showInTooltip))
            .apply(i, Unbreakable::new));
    public static final StreamCodec<ByteBuf, Unbreakable> STREAM_CODEC = ByteBufCodecs.BOOL
        .map(Unbreakable::new, Unbreakable::showInTooltip);
}
