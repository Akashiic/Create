package com.akashic.modern.client;

/** Quanto do tick atual já passou. */
public interface DeltaTracker {

    /** @param runsNormally falso para o valor parar junto com o jogo pausado */
    float getGameTimeDeltaPartialTick(boolean runsNormally);

    float getGameTimeDeltaTicks();

    default float getRealtimeDeltaTicks() {
        return getGameTimeDeltaTicks();
    }
}
