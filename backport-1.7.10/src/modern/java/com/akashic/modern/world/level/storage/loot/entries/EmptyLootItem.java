package com.akashic.modern.world.level.storage.loot.entries;

import java.util.function.Consumer;

import net.minecraft.item.ItemStack;

import com.akashic.modern.world.level.storage.loot.LootContext;

import com.mojang.serialization.MapCodec;

/** Chance de não cair nada. */
final class EmptyLootItem extends LootPoolSingletonContainer {

    static final MapCodec<EmptyLootItem> CODEC = Common.CODEC.xmap(EmptyLootItem::new, e -> e.common);

    private EmptyLootItem(Common common) {
        super(common);
    }

    @Override
    void create(Consumer<ItemStack> output, LootContext context) {}
}
