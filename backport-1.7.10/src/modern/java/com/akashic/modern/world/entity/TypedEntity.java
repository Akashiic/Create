package com.akashic.modern.world.entity;

/** Entidade do port, que sabe o próprio tipo. */
public interface TypedEntity {

    /** @return o tipo, ou {@code null} enquanto o construtor do jogo ainda está rodando */
    EntityType<?> modernType();
}
