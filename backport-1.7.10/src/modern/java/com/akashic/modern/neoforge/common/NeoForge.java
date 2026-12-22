package com.akashic.modern.neoforge.common;

import com.akashic.modern.neoforged.bus.EventBus;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

/** Barramento dos eventos do jogo. Os do 1.7.10 são traduzidos e chegam por aqui. */
public final class NeoForge {

    public static final String MOD_ID = "neoforge";

    public static final IEventBus EVENT_BUS = new EventBus("jogo", type -> !IModBusEvent.class.isAssignableFrom(type));

    private NeoForge() {}
}
