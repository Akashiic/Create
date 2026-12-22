package com.akashic.modern.client.particle;

import net.minecraft.client.multiplayer.WorldClient;

import com.akashic.modern.core.particles.ParticleOptions;

/** Quem cria as partículas de um tipo. Pode devolver {@code null} para não criar nenhuma. */
@FunctionalInterface
public interface ParticleProvider<T extends ParticleOptions> {

    Particle createParticle(T options, WorldClient level, double x, double y, double z, double xSpeed, double ySpeed,
        double zSpeed);

    /** Para partículas que só precisam de um dos desenhos, tirado na sorte por quem chama. */
    @FunctionalInterface
    interface Sprite<T extends ParticleOptions> {

        TextureSheetParticle createParticle(T options, WorldClient level, double x, double y, double z, double xSpeed,
            double ySpeed, double zSpeed);
    }
}
