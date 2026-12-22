package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;

import com.akashic.modern.core.NonNullList;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Receita que troca um item por outro. */
public abstract class SingleItemRecipe implements Recipe<SingleRecipeInput> {

    protected final Ingredient ingredient;
    protected final ItemStack result;
    protected final String group;
    private final RecipeType<?> type;
    private final RecipeSerializer<?> serializer;

    public SingleItemRecipe(RecipeType<?> type, RecipeSerializer<?> serializer, String group, Ingredient ingredient,
        ItemStack result) {
        this.type = type;
        this.serializer = serializer;
        this.group = group;
        this.ingredient = ingredient;
        this.result = result;
    }

    @Override
    public RecipeType<?> getType() {
        return type;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return serializer;
    }

    @Override
    public String getGroup() {
        return group;
    }

    @Override
    public ItemStack getResultItem() {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return result.copy();
    }

    @FunctionalInterface
    public interface Factory<T extends SingleItemRecipe> {

        T create(String group, Ingredient ingredient, ItemStack result);
    }

    public static class Serializer<T extends SingleItemRecipe> implements RecipeSerializer<T> {

        private final MapCodec<T> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

        protected Serializer(Factory<T> factory) {
            codec = RecordCodecBuilder.mapCodec(
                i -> i.group(
                    Codec.STRING.optionalFieldOf("group", "")
                        .forGetter(r -> r.group),
                    Ingredient.CODEC_NONEMPTY.fieldOf("ingredient")
                        .forGetter(r -> r.ingredient),
                    ItemStack.CODEC.fieldOf("result")
                        .forGetter(r -> r.result))
                    .apply(i, factory::create));
            streamCodec = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8,
                r -> r.group,
                Ingredient.CONTENTS_STREAM_CODEC,
                r -> r.ingredient,
                ItemStack.STREAM_CODEC,
                r -> r.result,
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
}
