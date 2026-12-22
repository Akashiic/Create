package com.akashic.modern.neoforge.registries.datamaps.builtin;

import net.minecraft.block.Block;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Bloco em que outro se transforma. */
public record Oxidizable(Block nextOxidationStage) {

    public static final Codec<Oxidizable> CODEC = Codec.withAlternative(
        RecordCodecBuilder.create(
            in -> in.group(
                BuiltInRegistries.BLOCK.byNameCodec()
                    .fieldOf("next_oxidation_stage")
                    .forGetter(Oxidizable::nextOxidationStage))
                .apply(in, Oxidizable::new)),
        BuiltInRegistries.BLOCK.byNameCodec()
            .xmap(Oxidizable::new, Oxidizable::nextOxidationStage));
}
