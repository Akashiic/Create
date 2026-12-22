package com.akashic.modern.world.inventory;

import java.util.List;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.crafting.CraftingInput;

/** Inventário em forma de grade de criação. */
public interface CraftingContainer extends IInventory {

    int getWidth();

    int getHeight();

    List<ItemStack> getItems();

    default CraftingInput asCraftInput() {
        return asPositionedCraftInput().input();
    }

    default CraftingInput.Positioned asPositionedCraftInput() {
        return CraftingInput.ofPositioned(getWidth(), getHeight(), getItems());
    }
}
