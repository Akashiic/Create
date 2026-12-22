package com.akashic.modern.ext;

import net.minecraft.nbt.NBTTagList;
import com.akashic.modern.world.item.ItemStacks;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.core.NonNullList;
import com.akashic.modern.world.InteractionHand;

/** Métodos do jogo moderno acrescentados a {@link InventoryPlayer}. */
public interface InventoryExt {

    private InventoryPlayer self() {
        return (InventoryPlayer) this;
    }

    default ItemStack getItem(int slot) {
        return ItemStacks.wrap(self().getStackInSlot(slot));
    }

    default void setItem(int slot, ItemStack stack) {
        self().setInventorySlotContents(slot, ItemStacks.unwrap(stack));
    }

    default ItemStack removeItem(int slot, int amount) {
        return ItemStacks.wrap(self().decrStackSize(slot, amount));
    }

    /** Tira a própria pilha, comparada por identidade. */
    default void removeItem(ItemStack stack) {
        for (int i = 0; i < self().getSizeInventory(); i++) if (self().getStackInSlot(i) == stack) {
            self().setInventorySlotContents(i, null);
            return;
        }
    }

    default ItemStack getSelected() {
        return ItemStacks.wrap(self().getCurrentItem());
    }

    default int getContainerSize() {
        return self().getSizeInventory();
    }

    static int getSelectionSize() {
        return 9;
    }

    static boolean isHotbarSlot(int slot) {
        return slot >= 0 && slot < 9;
    }

    /** Guarda o que couber e deixa o resto em {@code stack}. */
    default boolean add(ItemStack stack) {
        return !stack.isEmpty() && self().addItemStackToInventory(stack);
    }

    /** Guarda a pilha e joga no chão o que não couber. */
    default void placeItemBackInInventory(ItemStack stack) {
        if (stack.isEmpty() || self().player.worldObj.isRemote) return;
        self().addItemStackToInventory(stack);
        if (!stack.isEmpty()) self().player.dropPlayerItemWithRandomChoice(stack, false);
        if (self().player instanceof EntityPlayerMP server) server.inventoryContainer.detectAndSendChanges();
    }

    default int findSlotMatchingItem(ItemStack stack) {
        for (int i = 0; i < self().mainInventory.length; i++)
            if (ItemStacks.isSameItemSameComponents(getItem(i), stack) && !stack.isEmpty()) return i;
        return -1;
    }

    default void setChanged() {
        self().markDirty();
    }

    /** As 36 pilhas do jogador, que mudam junto com a lista. */
    default NonNullList<ItemStack> items() {
        return NonNullList.view(ItemStacks.EMPTY, self().mainInventory.length, this::getItem, this::setItem);
    }

    /** Armadura, dos pés à cabeça. */
    default NonNullList<ItemStack> armor() {
        int first = self().mainInventory.length;
        return NonNullList
            .view(ItemStacks.EMPTY, self().armorInventory.length, i -> getItem(first + i), (i, s) -> setItem(first + i, s));
    }

    /** A outra mão, que fica onde o Backhand a guarda. */
    default NonNullList<ItemStack> offhand() {
        return NonNullList.view(
            ItemStacks.EMPTY,
            1,
            i -> self().player.getItemInHand(InteractionHand.OFF_HAND),
            (i, s) -> self().player.setItemInHand(InteractionHand.OFF_HAND, s));
    }

    default NBTTagList save(NBTTagList into) {
        return self().writeToNBT(into);
    }

    default void load(NBTTagList from) {
        self().readFromNBT(from);
    }

    default void dropAll() {
        self().dropAllItems();
    }
}
