package com.akashic.modern.neoforge.registries.datamaps.builtin;

import net.minecraft.block.Block;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Bloco em que outro se transforma. */
public record Waxable(Block waxed) {

    public static final Codec<Waxable> CODEC = Codec.withAlternative(
        RecordCodecBuilder.create(
            in -> in.group(
                BuiltInRegistries.BLOCK.byNameCodec()
                    .fieldOf("waxed")
                    .forGetter(Waxable::waxed))
                .apply(in, Waxable::new)),
        BuiltInRegistries.BLOCK.byNameCodec()
            .xmap(Waxable::new, Waxable::waxed));
}
