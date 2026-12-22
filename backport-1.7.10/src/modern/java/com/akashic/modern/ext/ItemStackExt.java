package com.akashic.modern.ext;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.item.ItemStacks;

/** Métodos do jogo moderno acrescentados a {@link ItemStack}. */
public interface ItemStackExt {

    private ItemStack stack() {
        return (ItemStack) (Object) this;
    }

    default boolean isEmpty() {
        return stack().getItem() == null || stack().stackSize <= 0;
    }

    default int getCount() {
        return isEmpty() ? 0 : stack().stackSize;
    }

    default void setCount(int count) {
        stack().stackSize = count;
    }

    default void grow(int amount) {
        stack().stackSize += amount;
    }

    default void shrink(int amount) {
        stack().stackSize -= amount;
    }

    default ItemStack split(int amount) {
        int taken = Math.min(amount, getCount());
        ItemStack result = copyWithCount(taken);
        shrink(taken);
        return result;
    }

    default ItemStack copyWithCount(int count) {
        if (isEmpty() || count <= 0) return ItemStacks.EMPTY;
        ItemStack copy = stack().copy();
        copy.stackSize = count;
        return copy;
    }

    default boolean is(Item item) {
        return stack().getItem() == item;
    }

    default boolean is(TagKey<Item> tag) {
        return !isEmpty() && TagManager.contains(tag, stack().getItem(), stack().getItemDamage());
    }

    default boolean is(Block block) {
        return !isEmpty() && Block.getBlockFromItem(stack().getItem()) == block && stack().getItem() != null;
    }
}
