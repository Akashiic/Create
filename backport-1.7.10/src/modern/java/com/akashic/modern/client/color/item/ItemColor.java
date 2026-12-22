package com.akashic.modern.client.color.item;

import net.minecraft.item.ItemStack;

/** Cor de uma face de item com "tintindex". */
@FunctionalInterface
public interface ItemColor {

    int getColor(ItemStack stack, int tintIndex);
}
