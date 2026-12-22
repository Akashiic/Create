package com.akashic.modern.neoforge.event;

import java.util.ArrayList;
import java.util.List;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.server.packs.resources.PreparableReloadListener;

/** Hora de dizer quem quer ser avisado quando os dados do jogo forem carregados. Dispara a cada carga. */
public class AddReloadListenerEvent extends Event {

    private final List<PreparableReloadListener> listeners = new ArrayList<>();

    public void addListener(PreparableReloadListener listener) {
        listeners.add(listener);
    }

    public List<PreparableReloadListener> getListeners() {
        return List.copyOf(listeners);
    }
}
