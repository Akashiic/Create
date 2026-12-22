package com.akashic.modern.world.level.storage.loot.functions;

import java.util.List;

import net.minecraft.item.ItemStack;

import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;
import com.akashic.modern.world.level.storage.loot.predicates.LootItemCondition;

import com.mojang.serialization.MapCodec;

/** Numa explosão, cada unidade sobra com chance de um para a força dela. */
public record ApplyExplosionDecay(List<LootItemCondition> conditions) implements LootItemFunction {

    static final MapCodec<ApplyExplosionDecay> CODEC = LootItemCondition.CODEC.listOf()
        .optionalFieldOf("conditions", List.of())
        .xmap(ApplyExplosionDecay::new, ApplyExplosionDecay::conditions);

    public static Builder explosionDecay() {
        return () -> new ApplyExplosionDecay(List.of());
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        Float radius = context.getParamOrNull(LootContextParams.EXPLOSION_RADIUS);
        if (radius == null) return stack;
        int left = 0;
        for (int i = stack.getCount(); i > 0; i--) if (context.getRandom()
            .nextFloat() <= 1 / radius) left++;
        stack.setCount(left);
        return stack;
    }
}
