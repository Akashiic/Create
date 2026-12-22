package com.akashic.modern.core.particles;

/** Uma partícula com os dados de que ela precisa: cor, bloco, item... */
public interface ParticleOptions {

    ParticleType<?> getType();
}
