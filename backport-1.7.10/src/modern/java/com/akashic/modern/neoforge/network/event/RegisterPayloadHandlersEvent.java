package com.akashic.modern.neoforge.network.event;

import com.akashic.modern.neoforge.network.registration.PayloadRegistrar;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

/** Hora de registrar os pacotes, depois da preparação dos mods. */
public class RegisterPayloadHandlersEvent extends Event implements IModBusEvent {

    public PayloadRegistrar registrar(String version) {
        return new PayloadRegistrar(version);
    }
}
