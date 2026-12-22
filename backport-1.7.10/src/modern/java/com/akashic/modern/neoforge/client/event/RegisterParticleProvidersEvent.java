package com.akashic.modern.neoforge.client.event;

import com.akashic.modern.client.particle.ParticleEngine;
import com.akashic.modern.client.particle.ParticleProvider;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticleType;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

/** Hora de dizer quem cria as partículas de cada tipo. Acontece antes de os desenhos delas serem lidos. */
public class RegisterParticleProvidersEvent extends Event implements IModBusEvent {

    private final ParticleEngine engine;

    public RegisterParticleProvidersEvent(ParticleEngine engine) {
        this.engine = engine;
    }

    /** Para partículas que se desenham sozinhas. */
    public <T extends ParticleOptions> void registerSpecial(ParticleType<T> type, ParticleProvider<T> provider) {
        engine.register(type, provider);
    }

    /** Para partículas com um desenho só, sorteado entre os do arquivo. */
    public <T extends ParticleOptions> void registerSprite(ParticleType<T> type, ParticleProvider.Sprite<T> provider) {
        engine.registerSprite(type, provider);
    }

    /** Para partículas que escolhem entre os desenhos do arquivo {@code particles/<nome>.json}. */
    public <T extends ParticleOptions> void registerSpriteSet(ParticleType<T> type,
        ParticleEngine.SpriteParticleRegistration<T> registration) {
        engine.registerSpriteSet(type, registration);
    }
}
