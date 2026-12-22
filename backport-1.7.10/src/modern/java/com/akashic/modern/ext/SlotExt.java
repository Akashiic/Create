package com.akashic.modern.ext;

import com.akashic.modern.world.item.ItemStacks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/** Métodos do jogo moderno acrescentados a {@link Slot}. */
public interface SlotExt {

    private Slot self() {
        return (Slot) this;
    }

    default ItemStack getItem() {
        return ItemStacks.wrap(self().getStack());
    }

    default boolean hasItem() {
        return self().getHasStack();
    }

    default void set(ItemStack stack) {
        self().putStack(ItemStacks.unwrap(stack));
    }

    default void setByPlayer(ItemStack stack) {
        set(stack);
    }

    default void setChanged() {
        self().onSlotChanged();
    }

    default int getMaxStackSize() {
        return self().getSlotStackLimit();
    }

    default int getMaxStackSize(ItemStack stack) {
        return Math.min(getMaxStackSize(), stack.getMaxStackSize());
    }

    default boolean mayPlace(ItemStack stack) {
        return self().isItemValid(ItemStacks.unwrap(stack));
    }

    default boolean mayPickup(EntityPlayer player) {
        return self().canTakeStack(player);
    }

    default ItemStack remove(int amount) {
        return ItemStacks.wrap(self().decrStackSize(amount));
    }
}
