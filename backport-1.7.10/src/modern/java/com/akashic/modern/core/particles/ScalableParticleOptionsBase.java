package com.akashic.modern.core.particles;

import com.akashic.modern.util.Mth;

/** Partícula com tamanho próprio, entre um centésimo e quatro vezes o normal. */
public abstract class ScalableParticleOptionsBase implements ParticleOptions {

    public static final float MIN_SCALE = 0.01F;
    public static final float MAX_SCALE = 4;

    private final float scale;

    protected ScalableParticleOptionsBase(float scale) {
        this.scale = Mth.clamp(scale, MIN_SCALE, MAX_SCALE);
    }

    public float getScale() {
        return scale;
    }
}
