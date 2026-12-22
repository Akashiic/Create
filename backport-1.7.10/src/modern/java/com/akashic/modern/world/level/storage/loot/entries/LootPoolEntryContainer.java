package com.akashic.modern.world.level.storage.loot.entries;

import java.util.List;
import java.util.function.Consumer;

import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.LootTypes;
import com.akashic.modern.world.level.storage.loot.predicates.LootItemCondition;

import com.mojang.serialization.Codec;

/** Entrada de um sorteio. Pode oferecer um item, vários ou nenhum. */
public interface LootPoolEntryContainer {

    Codec<LootPoolEntryContainer> CODEC = new LootTypes<LootPoolEntryContainer>("type")
        .add("item", LootItem.class, LootItem.CODEC)
        .add("empty", EmptyLootItem.class, EmptyLootItem.CODEC)
        .add("dynamic", DynamicLoot.class, DynamicLoot.CODEC)
        .add("alternatives", AlternativesEntry.class, AlternativesEntry.CODEC)
        .codec();

    List<LootItemCondition> conditions();

    /** Entrega o que pode ser sorteado. {@code false} se as condições não deixam. */
    boolean expand(LootContext context, Consumer<LootPoolEntry> output);

    /** @param <B> o próprio construtor */
    interface Builder<B extends Builder<B>> {

        LootPoolEntryContainer build();

        B when(LootItemCondition.Builder condition);

        /** Esta entrada e, se as condições dela não deixarem, a outra. */
        default AlternativesEntry.Builder otherwise(Builder<?> other) {
            return new AlternativesEntry.Builder(this, other);
        }
    }
}
