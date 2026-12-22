package com.akashic.modern.world.level;

import net.minecraft.item.Item;

/** Algo que tem um item. */
@FunctionalInterface
public interface ItemLike {

    Item asItem();
}
