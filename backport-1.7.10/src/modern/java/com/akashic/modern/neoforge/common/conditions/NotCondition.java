package com.akashic.modern.neoforge.common.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public record NotCondition(ICondition value) implements ICondition {

    public static final MapCodec<NotCondition> CODEC = Codec.lazyInitialized(() -> ICondition.CODEC)
        .fieldOf("value")
        .xmap(NotCondition::new, NotCondition::value);

    @Override
    public boolean test(IContext context) {
        return !value.test(context);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
