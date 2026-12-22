package com.akashic.modern.world.level.storage.loot.predicates;

import com.akashic.modern.world.level.storage.loot.LootContext;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public record InvertedLootItemCondition(LootItemCondition term) implements LootItemCondition {

    static final MapCodec<InvertedLootItemCondition> CODEC = Codec.lazyInitialized(() -> LootItemCondition.CODEC)
        .fieldOf("term")
        .xmap(InvertedLootItemCondition::new, InvertedLootItemCondition::term);

    @Override
    public boolean test(LootContext context) {
        return !term.test(context);
    }
}
