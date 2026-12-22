package com.akashic.modern.neoforge.event;

import com.akashic.modern.neoforged.bus.api.Event;

/** As tags e as receitas acabaram de ser carregadas. */
public class TagsUpdatedEvent extends Event {

    public enum UpdateCause {
        SERVER_DATA_LOAD,
        CLIENT_PACKET_RECEIVED
    }

    private final UpdateCause updateCause;
    private final boolean integratedServer;

    public TagsUpdatedEvent(UpdateCause updateCause, boolean integratedServer) {
        this.updateCause = updateCause;
        this.integratedServer = integratedServer;
    }

    public UpdateCause getUpdateCause() {
        return updateCause;
    }

    /**
     * Se é hora de refazer o que fica guardado em campos estáticos. O cliente que joga no próprio servidor recebe as
     * tags duas vezes e só precisa disso na primeira.
     */
    public boolean shouldUpdateStaticData() {
        return updateCause == UpdateCause.SERVER_DATA_LOAD || !integratedServer;
    }
}
