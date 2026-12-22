package com.akashic.modern.neoforge.fluids.crafting;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

/** Espécie de ingrediente de fluido: como ele é lido de uma receita e como vai pela rede. */
public record FluidIngredientType<T extends FluidIngredient> (MapCodec<T> codec,
    StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {

    public FluidIngredientType(MapCodec<T> codec) {
        this(codec, ByteBufCodecs.fromCodec(codec.codec()));
    }
}
