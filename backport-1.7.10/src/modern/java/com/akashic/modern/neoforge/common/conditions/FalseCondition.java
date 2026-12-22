package com.akashic.modern.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;

public enum FalseCondition implements ICondition {

    INSTANCE;

    public static final MapCodec<FalseCondition> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public boolean test(IContext context) {
        return false;
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
