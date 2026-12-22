package com.tterrag.registrate.util.entry;

import net.minecraft.item.Item;

import com.akashic.modern.resources.ResourceKey;
import com.tterrag.registrate.AbstractRegistrate;

public class ItemEntry<T extends Item> extends ItemProviderEntry<Item, T> {

    public ItemEntry(AbstractRegistrate<?> owner, ResourceKey<Item> key) {
        super(owner, key);
    }
}
