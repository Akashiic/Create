package com.akashic.modern.world.item.crafting;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.NonNullList;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.world.item.ItemStacks;
import com.mojang.serialization.Codec;

public interface Recipe<T extends RecipeInput> {

    Codec<Recipe<?>> CODEC = Codec.lazyInitialized(() -> {
        RecipeSerializer.init();
        return BuiltInRegistries.RECIPE_SERIALIZER.byNameCodec();
    })
        .dispatch(Recipe::getSerializer, RecipeSerializer::codec);
    StreamCodec<RegistryFriendlyByteBuf, Recipe<?>> STREAM_CODEC = ByteBufCodecs.registry(Registries.RECIPE_SERIALIZER)
        .dispatch(Recipe::getSerializer, RecipeSerializer::streamCodec);

    boolean matches(T input, World level);

    ItemStack assemble(T input);

    boolean canCraftInDimensions(int width, int height);

    /** Resultado para mostrar em telas. O de verdade vem de {@link #assemble}. Não altere. */
    ItemStack getResultItem();

    default ItemStack assemble(T input, HolderLookup.Provider registries) {
        return assemble(input);
    }

    default ItemStack getResultItem(HolderLookup.Provider registries) {
        return getResultItem();
    }

    /** O que sobra em cada espaço depois de criar, como o balde vazio de um balde de leite. */
    default NonNullList<ItemStack> getRemainingItems(T input) {
        NonNullList<ItemStack> left = NonNullList.withSize(input.size(), ItemStacks.EMPTY);
        for (int i = 0; i < left.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.hasCraftingRemainingItem()) continue;
            ItemStack remainder = stack.getCraftingRemainingItem();
            // No 1.7.10 uma ferramenta gasta na criação volta com o dano além do limite quando quebra.
            if (!remainder.isEmpty() && remainder.isItemStackDamageable()
                && remainder.getItemDamage() > remainder.getMaxDamage()) continue;
            left.set(i, remainder);
        }
        return left;
    }

    default NonNullList<Ingredient> getIngredients() {
        return NonNullList.create();
    }

    default boolean isSpecial() {
        return false;
    }

    default boolean showNotification() {
        return true;
    }

    default String getGroup() {
        return "";
    }

    default ItemStack getToastSymbol() {
        return new ItemStack(Blocks.crafting_table);
    }

    RecipeSerializer<?> getSerializer();

    RecipeType<?> getType();

    default boolean isIncomplete() {
        NonNullList<Ingredient> ingredients = getIngredients();
        return ingredients.isEmpty() || ingredients.stream()
            .anyMatch(Ingredient::hasNoItems);
    }
}
