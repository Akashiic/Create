package com.akashic.modern.neoforge.client.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.server.packs.resources.PreparableReloadListener;

/** Hora de dizer quem quer ser avisado a cada carga de texturas, modelos e sons. */
public class RegisterClientReloadListenersEvent extends Event implements IModBusEvent {

    private final List<PreparableReloadListener> listeners = new ArrayList<>();

    public void registerReloadListener(PreparableReloadListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public List<PreparableReloadListener> getListeners() {
        return List.copyOf(listeners);
    }
}
