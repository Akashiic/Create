package com.akashic.modern.world.item.crafting;

import java.util.function.Function;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Troca o item da base mantendo os dados dele, como nome e encantamentos. */
public class SmithingTransformRecipe implements SmithingRecipe {

    public final Ingredient template;
    public final Ingredient base;
    public final Ingredient addition;
    public final ItemStack result;

    public SmithingTransformRecipe(Ingredient template, Ingredient base, Ingredient addition, ItemStack result) {
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.result = result;
    }

    @Override
    public boolean matches(SmithingRecipeInput input, World level) {
        return template.test(input.template()) && base.test(input.base()) && addition.test(input.addition());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        ItemStack made = result.copy();
        made.applyComponents(
            input.base()
                .getComponentsPatch());
        return made;
    }

    @Override
    public ItemStack getResultItem() {
        return result;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return template.test(stack);
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return base.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public boolean isIncomplete() {
        return !template.isEmpty() && template.hasNoItems() || base.hasNoItems() || addition.hasNoItems();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.SMITHING_TRANSFORM;
    }

    public static class Serializer implements RecipeSerializer<SmithingTransformRecipe> {

        /** A bancada de ferraria do Et Futurum é de antes dos moldes, que não existem lá. Sem o item, o espaço é vazio. */
        private static final Codec<Ingredient> TEMPLATE = Codec.either(Ingredient.CODEC, Codec.PASSTHROUGH)
            .xmap(found -> found.map(Function.identity(), missing -> Ingredient.EMPTY), Either::left);

        private static final MapCodec<SmithingTransformRecipe> CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                TEMPLATE.fieldOf("template")
                    .forGetter(r -> r.template),
                Ingredient.CODEC.fieldOf("base")
                    .forGetter(r -> r.base),
                Ingredient.CODEC.fieldOf("addition")
                    .forGetter(r -> r.addition),
                ItemStack.CODEC.fieldOf("result")
                    .forGetter(r -> r.result))
                .apply(i, SmithingTransformRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, SmithingTransformRecipe> STREAM_CODEC = StreamCodec
            .composite(
                Ingredient.CONTENTS_STREAM_CODEC,
                r -> r.template,
                Ingredient.CONTENTS_STREAM_CODEC,
                r -> r.base,
                Ingredient.CONTENTS_STREAM_CODEC,
                r -> r.addition,
                ItemStack.STREAM_CODEC,
                r -> r.result,
                SmithingTransformRecipe::new);

        @Override
        public MapCodec<SmithingTransformRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SmithingTransformRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
