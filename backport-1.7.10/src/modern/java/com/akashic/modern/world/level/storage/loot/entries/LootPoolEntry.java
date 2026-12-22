package com.akashic.modern.world.level.storage.loot.entries;

import java.util.function.Consumer;

import net.minecraft.item.ItemStack;

import com.akashic.modern.world.level.storage.loot.LootContext;

/** Algo que pode ser sorteado. */
public interface LootPoolEntry {

    int getWeight(float luck);

    void createItemStack(Consumer<ItemStack> output, LootContext context);
}
