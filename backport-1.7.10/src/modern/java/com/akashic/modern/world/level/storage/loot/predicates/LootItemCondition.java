package com.akashic.modern.world.level.storage.loot.predicates;

import java.util.List;
import java.util.function.Predicate;

import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.LootTypes;

import com.mojang.serialization.Codec;

/** Condição para um item cair ou para uma função valer. */
public interface LootItemCondition extends Predicate<LootContext> {

    Codec<LootItemCondition> CODEC = new LootTypes<LootItemCondition>("condition")
        .add("survives_explosion", ExplosionCondition.class, ExplosionCondition.CODEC)
        .add("block_state_property", LootItemBlockStatePropertyCondition.class, LootItemBlockStatePropertyCondition.CODEC)
        .add("match_tool", MatchTool.class, MatchTool.CODEC)
        .add("inverted", InvertedLootItemCondition.class, InvertedLootItemCondition.CODEC)
        .codec();

    static boolean all(List<LootItemCondition> conditions, LootContext context) {
        for (LootItemCondition condition : conditions) if (!condition.test(context)) return false;
        return true;
    }

    @FunctionalInterface
    interface Builder {

        LootItemCondition build();

        default Builder invert() {
            return () -> new InvertedLootItemCondition(build());
        }
    }
}
