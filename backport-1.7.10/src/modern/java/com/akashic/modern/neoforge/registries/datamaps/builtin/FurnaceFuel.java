package com.akashic.modern.neoforge.registries.datamaps.builtin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** @param burnTime em tiques */
public record FurnaceFuel(int burnTime) {

    static final Codec<FurnaceFuel> BURN_TIME_CODEC = Codec.intRange(1, Integer.MAX_VALUE)
        .xmap(FurnaceFuel::new, FurnaceFuel::burnTime);

    public static final Codec<FurnaceFuel> CODEC = Codec.withAlternative(
        RecordCodecBuilder.create(
            in -> in.group(
                Codec.intRange(1, Integer.MAX_VALUE)
                    .fieldOf("burn_time")
                    .forGetter(FurnaceFuel::burnTime))
                .apply(in, FurnaceFuel::new)),
        BURN_TIME_CODEC);
}
