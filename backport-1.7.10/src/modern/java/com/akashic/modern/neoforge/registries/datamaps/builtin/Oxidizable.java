package com.akashic.modern.neoforge.registries.datamaps.builtin;

import net.minecraft.block.Block;

import com.akashic.modern.core.registries.BuiltInRegistries;

import com.mojang.serialization.Codec;

/** O que um bloco vira quando oxida. */
public record Oxidizable(Block nextOxidationStage) {

    public static final Codec<Oxidizable> CODEC = BuiltInRegistries.BLOCK.byNameCodec()
        .fieldOf("next_oxidation_stage")
        .xmap(Oxidizable::new, Oxidizable::nextOxidationStage)
        .codec();
}
