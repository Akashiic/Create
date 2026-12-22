package com.akashic.modern.core.particles;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

public abstract class ParticleType<T extends ParticleOptions> {

    private final boolean overrideLimiter;

    protected ParticleType(boolean overrideLimiter) {
        this.overrideLimiter = overrideLimiter;
    }

    /** Aparece mesmo com as partículas no mínimo. */
    public boolean getOverrideLimiter() {
        return overrideLimiter;
    }

    public abstract MapCodec<T> codec();

    public abstract StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec();
}
