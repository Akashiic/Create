package com.akashic.modern.neoforge.common.crafting;

import java.util.stream.Stream;

import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.crafting.Ingredient;

/** Regra própria de um ingrediente. Precisa de {@code equals} e {@code hashCode}. */
public interface ICustomIngredient {

    boolean test(ItemStack stack);

    /** Exemplos do que é aceito, com as tags de agora. */
    Stream<ItemStack> getItems();

    /** Verdadeiro se só o item importa, sem os dados dele. */
    boolean isSimple();

    IngredientType<?> getType();

    default Ingredient toVanilla() {
        return new Ingredient(this);
    }
}
