package com.akashic.modern.world.level.storage.loot.providers.number;

import com.akashic.modern.world.level.storage.loot.LootContext;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Qualquer número entre dois, com a mesma chance. */
public record UniformGenerator(NumberProvider min, NumberProvider max) implements NumberProvider {

    static final MapCodec<UniformGenerator> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            Codec.lazyInitialized(() -> NumberProvider.CODEC)
                .fieldOf("min")
                .forGetter(UniformGenerator::min),
            Codec.lazyInitialized(() -> NumberProvider.CODEC)
                .fieldOf("max")
                .forGetter(UniformGenerator::max))
            .apply(i, UniformGenerator::new));

    public static UniformGenerator between(float min, float max) {
        return new UniformGenerator(ConstantValue.exactly(min), ConstantValue.exactly(max));
    }

    @Override
    public float getFloat(LootContext context) {
        float from = min.getFloat(context);
        return from + context.getRandom()
            .nextFloat() * (max.getFloat(context) - from);
    }

    @Override
    public int getInt(LootContext context) {
        int from = min.getInt(context);
        int to = max.getInt(context);
        return from >= to ? from
            : from + context.getRandom()
                .nextInt(to - from + 1);
    }
}
