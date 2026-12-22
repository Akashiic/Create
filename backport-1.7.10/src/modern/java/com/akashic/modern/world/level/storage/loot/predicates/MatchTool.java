package com.akashic.modern.world.level.storage.loot.predicates;

import java.util.Optional;

import net.minecraft.item.ItemStack;

import com.akashic.modern.advancements.critereon.ItemPredicate;
import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;

import com.mojang.serialization.MapCodec;

/** O bloco foi quebrado com uma ferramenta assim. */
public record MatchTool(Optional<ItemPredicate> predicate) implements LootItemCondition {

    static final MapCodec<MatchTool> CODEC = ItemPredicate.CODEC.optionalFieldOf("predicate")
        .xmap(MatchTool::new, MatchTool::predicate);

    public static LootItemCondition.Builder toolMatches(ItemPredicate.Builder predicate) {
        return () -> new MatchTool(Optional.of(predicate.build()));
    }

    @Override
    public boolean test(LootContext context) {
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
        return tool != null && (predicate.isEmpty() || predicate.get()
            .test(tool));
    }
}
