package com.akashic.modern.neoforge.internal;

/** Quanto o evento de tamanho mudou a altura dos olhos de um jogador. O mixin do jogador implementa. */
public interface PlayerEyes {

    /** Diferença para a altura comum, negativa se os olhos estão mais baixos; 0 para quem tem o tamanho comum. */
    float port$eyeOffset();
}
