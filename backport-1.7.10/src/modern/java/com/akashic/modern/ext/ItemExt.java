package com.akashic.modern.ext;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.level.ItemLike;

/** Métodos do jogo moderno acrescentados a {@link Item}. */
public interface ItemExt extends ItemLike {

    @Override
    default Item asItem() {
        return (Item) this;
    }

    default ItemStack getDefaultInstance() {
        return new ItemStack((Item) this);
    }
}
