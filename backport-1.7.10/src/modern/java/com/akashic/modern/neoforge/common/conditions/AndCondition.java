package com.akashic.modern.neoforge.common.conditions;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public record AndCondition(List<ICondition> children) implements ICondition {

    public static final MapCodec<AndCondition> CODEC = Codec.lazyInitialized(() -> ICondition.LIST_CODEC)
        .fieldOf("values")
        .xmap(AndCondition::new, AndCondition::children);

    @Override
    public boolean test(IContext context) {
        return children.stream()
            .allMatch(c -> c.test(context));
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
