package com.tterrag.registrate.util.entry;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.level.ItemLike;
import com.tterrag.registrate.AbstractRegistrate;

/** Objeto que tem um item. */
public class ItemProviderEntry<R extends ItemLike, S extends R> extends RegistryEntry<R, S> implements ItemLike {

    public ItemProviderEntry(AbstractRegistrate<?> owner, ResourceKey<R> key) {
        super(owner, key);
    }

    public ItemStack asStack() {
        return asStack(1);
    }

    public ItemStack asStack(int count) {
        return new ItemStack(asItem(), count);
    }

    public boolean isIn(ItemStack stack) {
        return is(stack.getItem());
    }

    public boolean is(Item item) {
        return asItem() == item;
    }

    @Override
    public Item asItem() {
        return get().asItem();
    }
}
