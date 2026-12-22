package com.akashic.modern.world.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Ponte entre as duas convenções de pilha vazia. O código do port usa sempre {@link #EMPTY}, nunca null; o 1.7.10 usa
 * null. Converta na fronteira: {@link #wrap} ao receber do jogo, {@link #unwrap} ao entregar.
 */
public final class ItemStacks {

    /** Sentinela. Não altere nem entregue ao jogo. */
    public static final ItemStack EMPTY = new ItemStack((Item) null, 0, 0);

    private ItemStacks() {}

    public static ItemStack wrap(ItemStack stack) {
        return stack == null || stack.isEmpty() ? EMPTY : stack;
    }

    public static ItemStack unwrap(ItemStack stack) {
        return stack == null || stack.isEmpty() ? null : stack;
    }

    public static boolean isSameItem(ItemStack a, ItemStack b) {
        return a.getItem() == b.getItem()
            && (a.isEmpty() || !a.getItem().getHasSubtypes() || a.getItemDamage() == b.getItemDamage());
    }

    public static boolean isSameItemSameComponents(ItemStack a, ItemStack b) {
        if (a.isEmpty() || b.isEmpty()) return a.isEmpty() && b.isEmpty();
        return a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b);
    }

    public static boolean matches(ItemStack a, ItemStack b) {
        return isSameItemSameComponents(a, b) && a.getCount() == b.getCount();
    }

    public static ItemStack copyWithCount(ItemStack stack, int count) {
        return stack.copyWithCount(count);
    }
}
