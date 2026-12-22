package com.akashic.modern.world.level.storage.loot.predicates;

import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;

import com.mojang.serialization.MapCodec;

/** Numa explosão, o item sobra com chance de um para a força dela. */
public final class ExplosionCondition implements LootItemCondition {

    private static final ExplosionCondition INSTANCE = new ExplosionCondition();
    static final MapCodec<ExplosionCondition> CODEC = MapCodec.unit(INSTANCE);

    private ExplosionCondition() {}

    public static LootItemCondition.Builder survivesExplosion() {
        return () -> INSTANCE;
    }

    @Override
    public boolean test(LootContext context) {
        Float radius = context.getParamOrNull(LootContextParams.EXPLOSION_RADIUS);
        return radius == null || context.getRandom()
            .nextFloat() <= 1 / radius;
    }
}
