package com.akashic.modern.ext;

import com.akashic.modern.client.particle.Particle;
import com.akashic.modern.client.particle.ParticleEngine;
import com.akashic.modern.core.particles.ParticleOptions;

/** Métodos do jogo moderno acrescentados a {@link net.minecraft.client.particle.EffectRenderer}. */
public interface ParticleEngineExt {

    default void add(Particle particle) {
        ParticleEngine.INSTANCE.add(particle);
    }

    default Particle createParticle(ParticleOptions options, double x, double y, double z, double xSpeed, double ySpeed,
        double zSpeed) {
        return ParticleEngine.INSTANCE.createParticle(options, x, y, z, xSpeed, ySpeed, zSpeed);
    }
}
