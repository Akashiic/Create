package com.akashic.modern.network.protocol.game;

/** O pacote é o do 1.7.10. Aqui só ficam os nomes que o jogo moderno dá a cada ação. */
public final class ServerboundPlayerActionPacket {

    /** Na ordem dos números que o 1.7.10 manda. */
    public enum Action {
        START_DESTROY_BLOCK,
        ABORT_DESTROY_BLOCK,
        STOP_DESTROY_BLOCK,
        DROP_ALL_ITEMS,
        DROP_ITEM,
        RELEASE_USE_ITEM
    }

    private ServerboundPlayerActionPacket() {}
}
