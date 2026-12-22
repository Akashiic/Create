package com.akashic.modern.client;

/** Quanto do tick atual já passou. */
public interface DeltaTracker {

    /** @param runsNormally falso para o valor parar junto com o jogo pausado */
    float getGameTimeDeltaPartialTick(boolean runsNormally);

    /** Quantos ticks passaram desde o quadro anterior. */
    float getGameTimeDeltaTicks();

    /** Como {@link #getGameTimeDeltaPartialTick}, mas sem parar com o jogo pausado. */
    float getDeltaTickResidual();

    default float getRealtimeDeltaTicks() {
        return getGameTimeDeltaTicks();
    }
}
