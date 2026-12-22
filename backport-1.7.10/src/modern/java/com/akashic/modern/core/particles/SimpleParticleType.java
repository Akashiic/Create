package com.akashic.modern.core.particles;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

/** Partícula sem dados. */
public class SimpleParticleType extends ParticleType<SimpleParticleType> implements ParticleOptions {

    private final MapCodec<SimpleParticleType> codec = MapCodec.unit(this);
    private final StreamCodec<RegistryFriendlyByteBuf, SimpleParticleType> streamCodec = StreamCodec.unit(this);

    public SimpleParticleType(boolean overrideLimiter) {
        super(overrideLimiter);
    }

    @Override
    public SimpleParticleType getType() {
        return this;
    }

    @Override
    public MapCodec<SimpleParticleType> codec() {
        return codec;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, SimpleParticleType> streamCodec() {
        return streamCodec;
    }
}
