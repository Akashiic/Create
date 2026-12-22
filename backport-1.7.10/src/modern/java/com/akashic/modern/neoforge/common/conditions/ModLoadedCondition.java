package com.akashic.modern.neoforge.common.conditions;

import com.akashic.modern.neoforged.fml.ModList;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public record ModLoadedCondition(String modid) implements ICondition {

    public static final MapCodec<ModLoadedCondition> CODEC = Codec.STRING.fieldOf("modid")
        .xmap(ModLoadedCondition::new, ModLoadedCondition::modid);

    @Override
    public boolean test(IContext context) {
        return ModList.get()
            .isLoaded(modid);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
