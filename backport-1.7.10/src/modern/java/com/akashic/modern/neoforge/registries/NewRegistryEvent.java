package com.akashic.modern.neoforge.registries;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

/** Hora de criar registros novos, antes de qualquer objeto ser registrado. */
public class NewRegistryEvent extends Event implements IModBusEvent {

    public <T> Registry<T> create(RegistryBuilder<T> builder) {
        Registry<T> registry = builder.create();
        register(registry);
        return registry;
    }

    public <T> void register(Registry<T> registry) {
        BuiltInRegistries.register(registry);
    }
}
