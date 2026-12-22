package com.akashic.modern.core;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.core.registries.Registries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

public record GlobalPos(ResourceKey<World> dimension, BlockPos pos) {

    private static final Codec<ResourceKey<World>> DIMENSION = ResourceLocation.CODEC
        .xmap(n -> ResourceKey.create(Registries.DIMENSION, n), ResourceKey::location);

    public static final Codec<GlobalPos> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            DIMENSION.fieldOf("dimension")
                .forGetter(GlobalPos::dimension),
            BlockPos.CODEC.fieldOf("pos")
                .forGetter(GlobalPos::pos))
            .apply(i, GlobalPos::new));
    public static final StreamCodec<ByteBuf, GlobalPos> STREAM_CODEC = StreamCodec.composite(
        ResourceLocation.STREAM_CODEC.map(n -> ResourceKey.create(Registries.DIMENSION, n), ResourceKey::location),
        GlobalPos::dimension,
        BlockPos.STREAM_CODEC,
        GlobalPos::pos,
        GlobalPos::new);

    public static GlobalPos of(ResourceKey<World> dimension, BlockPos pos) {
        return new GlobalPos(dimension, pos);
    }
}
