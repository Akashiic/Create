package com.akashic.modern.world.item.crafting;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;

/** Receita com o nome dela. Duas são iguais quando têm o mesmo nome. */
public record RecipeHolder<T extends Recipe<?>>(ResourceLocation id, T value) {

    public static final StreamCodec<RegistryFriendlyByteBuf, RecipeHolder<?>> STREAM_CODEC = StreamCodec
        .composite(ResourceLocation.STREAM_CODEC, RecipeHolder::id, Recipe.STREAM_CODEC, RecipeHolder::value, RecipeHolder::new);

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof RecipeHolder<?> r && r.id.equals(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
