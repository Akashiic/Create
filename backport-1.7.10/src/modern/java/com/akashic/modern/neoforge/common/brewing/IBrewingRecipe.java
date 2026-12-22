package com.akashic.modern.neoforge.common.brewing;

import net.minecraft.item.ItemStack;

/** Receita do suporte de poções que não é uma das do próprio jogo. */
public interface IBrewingRecipe {

    boolean isInput(ItemStack input);

    boolean isIngredient(ItemStack ingredient);

    /** @return a pilha vazia se estes dois não formam a receita */
    ItemStack getOutput(ItemStack input, ItemStack ingredient);
}
