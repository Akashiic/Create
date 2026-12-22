package com.akashic.modern.ext;

import com.akashic.modern.world.level.GameType;

/** Métodos do jogo moderno acrescentados a {@link net.minecraft.client.multiplayer.PlayerControllerMP}. */
public interface GameModeExt {

    /** Implementado no mixin, porque o modo é privado. */
    default GameType getPlayerMode() {
        throw new AssertionError();
    }
}
