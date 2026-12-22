package com.akashic.modern.ext;

import net.minecraft.item.ItemStack;

/** A poção arremessada, com os nomes do jogo moderno. Quem responde é o mixin, que alcança a pilha guardada nela. */
public interface PotionEntityExt {

    default ItemStack getItem() {
        throw new AssertionError("mixin");
    }

    default void setItem(ItemStack stack) {
        throw new AssertionError("mixin");
    }
}
