package com.akashic.modern.world.item;

import net.minecraft.item.ItemStack;

import com.akashic.modern.core.Flattening;

/** O élitro. É um item de outro mod, que pode não estar instalado, então não dá para reconhecê-lo pela classe. */
public final class ElytraItem {

    private ElytraItem() {}

    public static boolean is(ItemStack stack) {
        return stack.is(Flattening.itemHandle("elytra"));
    }
}
