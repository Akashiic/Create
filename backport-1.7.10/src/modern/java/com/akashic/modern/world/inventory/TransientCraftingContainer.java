package com.akashic.modern.world.inventory;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.ItemStacks;

/** Grade de criação que avisa o menu a cada mudança. É também a do 1.7.10, para as receitas dele. */
public class TransientCraftingContainer extends InventoryCrafting implements CraftingContainer {

    private final int width;
    private final int height;

    public TransientCraftingContainer(Container menu, int width, int height) {
        super(menu, width, height);
        this.width = width;
        this.height = height;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public List<ItemStack> getItems() {
        List<ItemStack> items = new ArrayList<>(getSizeInventory());
        for (int i = 0; i < getSizeInventory(); i++) items.add(getItem(i));
        return items;
    }

    public ItemStack getItem(int slot) {
        return ItemStacks.wrap(getStackInSlot(slot));
    }

    public void setItem(int slot, ItemStack stack) {
        setInventorySlotContents(slot, ItemStacks.unwrap(stack));
    }
}
