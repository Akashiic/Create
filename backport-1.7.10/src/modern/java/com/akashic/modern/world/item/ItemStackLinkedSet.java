package com.akashic.modern.world.item;

import java.util.Set;

import net.minecraft.item.ItemStack;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenCustomHashSet;

/** Conjuntos de pilhas que comparam o item e os dados dele, sem olhar a quantidade. */
public final class ItemStackLinkedSet {

    public static final Hash.Strategy<ItemStack> TYPE_AND_TAG = new Hash.Strategy<>() {

        @Override
        public int hashCode(ItemStack stack) {
            return ItemStacks.hashItemAndComponents(stack);
        }

        @Override
        public boolean equals(ItemStack a, ItemStack b) {
            return a == b
                || a != null && b != null && a.isEmpty() == b.isEmpty() && ItemStacks.isSameItemSameComponents(a, b);
        }
    };

    private ItemStackLinkedSet() {}

    public static Set<ItemStack> createTypeAndComponentsSet() {
        return new ObjectLinkedOpenCustomHashSet<>(TYPE_AND_TAG);
    }
}
