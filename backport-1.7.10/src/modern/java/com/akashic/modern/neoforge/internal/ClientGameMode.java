package com.akashic.modern.neoforge.internal;

/** O que a ponte dos cliques precisa do controle do jogador no cliente. Implementado por mixin. */
public interface ClientGameMode {

    /** Conta ao servidor qual item está na mão, se ele mudou. */
    void create$syncHeldItem();
}
