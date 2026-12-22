package com.akashic.modern.neoforge.registries.datamaps.builtin;

import com.akashic.modern.util.ExtraCodecs;

import com.mojang.serialization.Codec;

/** Tempo que um item queima na fornalha, em ticks. O arquivo pode trazer só o número. */
public record FurnaceFuel(int burnTime) {

    public static final Codec<FurnaceFuel> CODEC = Codec.withAlternative(
        ExtraCodecs.POSITIVE_INT.fieldOf("burn_time")
            .xmap(FurnaceFuel::new, FurnaceFuel::burnTime)
            .codec(),
        ExtraCodecs.POSITIVE_INT.xmap(FurnaceFuel::new, FurnaceFuel::burnTime));
}
