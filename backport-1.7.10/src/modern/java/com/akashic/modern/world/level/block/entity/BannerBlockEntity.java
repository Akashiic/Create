package com.akashic.modern.world.level.block.entity;

import net.minecraft.item.ItemStack;

/** O estandarte do Et Futurum. */
public interface BannerBlockEntity {

    /** Já existe no Et Futurum. */
    ItemStack createStack();

    /** O estandarte com a cor e os desenhos dele. */
    default ItemStack getItem() {
        return createStack();
    }
}
