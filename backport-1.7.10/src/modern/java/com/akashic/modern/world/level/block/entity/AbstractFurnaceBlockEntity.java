package com.akashic.modern.world.level.block.entity;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;

/** O que se pergunta à fornalha sem ter uma. */
public final class AbstractFurnaceBlockEntity {

    private AbstractFurnaceBlockEntity() {}

    public static boolean isFuel(ItemStack stack) {
        return !stack.isEmpty() && TileEntityFurnace.isItemFuel(stack);
    }
}
