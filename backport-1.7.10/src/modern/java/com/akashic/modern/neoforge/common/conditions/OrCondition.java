package com.akashic.modern.neoforge.common.conditions;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public record OrCondition(List<ICondition> children) implements ICondition {

    public static final MapCodec<OrCondition> CODEC = Codec.lazyInitialized(() -> ICondition.LIST_CODEC)
        .fieldOf("values")
        .xmap(OrCondition::new, OrCondition::children);

    @Override
    public boolean test(IContext context) {
        return children.stream()
            .anyMatch(c -> c.test(context));
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
