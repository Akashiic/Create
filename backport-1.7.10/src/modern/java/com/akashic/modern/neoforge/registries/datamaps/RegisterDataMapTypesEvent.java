package com.akashic.modern.neoforge.registries.datamaps;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

/** Hora de declarar as tabelas de dados. */
public class RegisterDataMapTypesEvent extends Event implements IModBusEvent {

    public <T, R> void register(DataMapType<R, T> type) {
        DataMaps.register(type);
    }
}
