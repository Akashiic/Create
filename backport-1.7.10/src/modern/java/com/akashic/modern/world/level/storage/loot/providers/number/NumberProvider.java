package com.akashic.modern.world.level.storage.loot.providers.number;

import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.LootTypes;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;

/** Número fixo ou sorteado. */
public interface NumberProvider {

    /** No arquivo, um número solto é um número fixo. */
    Codec<NumberProvider> CODEC = Codec.either(
        Codec.FLOAT,
        new LootTypes<NumberProvider>("type").add("constant", ConstantValue.class, ConstantValue.CODEC)
            .add("uniform", UniformGenerator.class, UniformGenerator.CODEC)
            .codec())
        .xmap(
            e -> e.map(ConstantValue::exactly, n -> n),
            n -> n instanceof ConstantValue c ? Either.left(c.value()) : Either.right(n));

    float getFloat(LootContext context);

    default int getInt(LootContext context) {
        return Math.round(getFloat(context));
    }
}
