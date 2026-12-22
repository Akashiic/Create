package com.akashic.modern.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;

public enum TrueCondition implements ICondition {

    INSTANCE;

    public static final MapCodec<TrueCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public boolean test(IContext context) {
        return true;
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
