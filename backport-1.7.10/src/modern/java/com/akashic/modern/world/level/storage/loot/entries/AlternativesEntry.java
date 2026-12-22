package com.akashic.modern.world.level.storage.loot.entries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.predicates.LootItemCondition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** A primeira das entradas que as condições deixarem. */
public record AlternativesEntry(List<LootPoolEntryContainer> children, List<LootItemCondition> conditions)
    implements LootPoolEntryContainer {

    static final MapCodec<AlternativesEntry> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            Codec.lazyInitialized(() -> LootPoolEntryContainer.CODEC)
                .listOf()
                .optionalFieldOf("children", List.of())
                .forGetter(AlternativesEntry::children),
            LootItemCondition.CODEC.listOf()
                .optionalFieldOf("conditions", List.of())
                .forGetter(AlternativesEntry::conditions))
            .apply(i, AlternativesEntry::new));

    @Override
    public boolean expand(LootContext context, Consumer<LootPoolEntry> output) {
        if (!LootItemCondition.all(conditions, context)) return false;
        for (LootPoolEntryContainer child : children) if (child.expand(context, output)) return true;
        return false;
    }

    public static final class Builder implements LootPoolEntryContainer.Builder<Builder> {

        private final List<LootPoolEntryContainer> children = new ArrayList<>();
        private final List<LootItemCondition> conditions = new ArrayList<>();

        Builder(LootPoolEntryContainer.Builder<?>... children) {
            for (LootPoolEntryContainer.Builder<?> child : children) this.children.add(child.build());
        }

        @Override
        public Builder otherwise(LootPoolEntryContainer.Builder<?> other) {
            children.add(other.build());
            return this;
        }

        @Override
        public Builder when(LootItemCondition.Builder condition) {
            conditions.add(condition.build());
            return this;
        }

        @Override
        public AlternativesEntry build() {
            return new AlternativesEntry(List.copyOf(children), List.copyOf(conditions));
        }
    }
}
