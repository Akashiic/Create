package com.tterrag.registrate.util;

import net.minecraft.item.Item;

import com.akashic.modern.tags.TagKey;
import com.akashic.modern.world.level.ItemLike;

/**
 * Ingrediente de uma receita gerada junto com o bloco. O port lê as receitas prontas, então isto só recebe os
 * argumentos que as declarações do Create passam.
 */
public final class DataIngredient {

    private static final DataIngredient UNUSED = new DataIngredient();

    private DataIngredient() {}

    public static DataIngredient items(ItemLike first, ItemLike... others) {
        return UNUSED;
    }

    public static DataIngredient tag(TagKey<Item> tag) {
        return UNUSED;
    }
}
