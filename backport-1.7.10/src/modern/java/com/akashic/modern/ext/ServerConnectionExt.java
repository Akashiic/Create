package com.akashic.modern.ext;

/** Acrescentado a {@link net.minecraft.network.NetHandlerPlayServer}. */
public interface ServerConnectionExt {

    /** Para o servidor não expulsar como trapaceiro um jogador que o Create mantém no ar. Implementado no mixin. */
    default void resetAboveGroundTicks() {
        throw new AssertionError();
    }
}
