package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class SimpleCookingSerializer<T extends AbstractCookingRecipe> implements RecipeSerializer<T> {

    private final MapCodec<T> codec;
    private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

    public SimpleCookingSerializer(AbstractCookingRecipe.Factory<T> factory, int defaultTime) {
        codec = RecordCodecBuilder.mapCodec(
            i -> i.group(
                Codec.STRING.optionalFieldOf("group", "")
                    .forGetter(AbstractCookingRecipe::getGroup),
                CookingBookCategory.CODEC.optionalFieldOf("category", CookingBookCategory.MISC)
                    .forGetter(AbstractCookingRecipe::category),
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient")
                    .forGetter(r -> r.ingredient),
                ItemStack.CODEC.fieldOf("result")
                    .forGetter(r -> r.result),
                Codec.FLOAT.optionalFieldOf("experience", 0F)
                    .forGetter(AbstractCookingRecipe::getExperience),
                Codec.INT.optionalFieldOf("cookingtime", defaultTime)
                    .forGetter(AbstractCookingRecipe::getCookingTime))
                .apply(i, factory::create));
        streamCodec = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            AbstractCookingRecipe::getGroup,
            CookingBookCategory.STREAM_CODEC,
            AbstractCookingRecipe::category,
            Ingredient.CONTENTS_STREAM_CODEC,
            r -> r.ingredient,
            ItemStack.STREAM_CODEC,
            r -> r.result,
            ByteBufCodecs.FLOAT,
            AbstractCookingRecipe::getExperience,
            ByteBufCodecs.VAR_INT,
            AbstractCookingRecipe::getCookingTime,
            factory::create);
    }

    @Override
    public MapCodec<T> codec() {
        return codec;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
        return streamCodec;
    }
}
