package com.akashic.modern.neoforge.registries.datamaps.builtin;

import net.minecraft.block.Block;

import com.akashic.modern.core.registries.BuiltInRegistries;

import com.mojang.serialization.Codec;

/** O que um bloco vira quando é encerado. */
public record Waxable(Block waxed) {

    public static final Codec<Waxable> CODEC = BuiltInRegistries.BLOCK.byNameCodec()
        .fieldOf("waxed")
        .xmap(Waxable::new, Waxable::waxed)
        .codec();
}
