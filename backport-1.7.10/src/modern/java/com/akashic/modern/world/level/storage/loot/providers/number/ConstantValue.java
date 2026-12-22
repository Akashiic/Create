package com.akashic.modern.world.level.storage.loot.providers.number;

import com.akashic.modern.world.level.storage.loot.LootContext;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public record ConstantValue(float value) implements NumberProvider {

    static final MapCodec<ConstantValue> CODEC = Codec.FLOAT.fieldOf("value")
        .xmap(ConstantValue::new, ConstantValue::value);

    public static ConstantValue exactly(float value) {
        return new ConstantValue(value);
    }

    @Override
    public float getFloat(LootContext context) {
        return value;
    }
}
