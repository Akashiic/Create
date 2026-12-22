package com.akashic.modern.world.item.armortrim;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

/** Enfeite de uma armadura. */
public record ArmorTrim(Holder<TrimMaterial> material, Holder<TrimPattern> pattern) {

    public static final Codec<ArmorTrim> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            BuiltInRegistries.get(Registries.TRIM_MATERIAL)
                .holderByNameCodec()
                .fieldOf("material")
                .forGetter(ArmorTrim::material),
            BuiltInRegistries.get(Registries.TRIM_PATTERN)
                .holderByNameCodec()
                .fieldOf("pattern")
                .forGetter(ArmorTrim::pattern))
            .apply(i, ArmorTrim::new));
    public static final StreamCodec<ByteBuf, ArmorTrim> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
}
