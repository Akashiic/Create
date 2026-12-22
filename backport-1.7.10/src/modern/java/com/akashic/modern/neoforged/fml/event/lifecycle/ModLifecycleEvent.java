package com.akashic.modern.neoforged.fml.event.lifecycle;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.ModContainer;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

/** Etapa do carregamento. Cada mod recebe um evento só dele. */
public abstract class ModLifecycleEvent extends Event implements IModBusEvent {

    private final ModContainer container;

    protected ModLifecycleEvent(ModContainer container) {
        this.container = container;
    }

    public ModContainer getContainer() {
        return container;
    }

    public final String description() {
        return getClass().getSimpleName();
    }

    @Override
    public String toString() {
        return description() + "[" + container.getModId() + "]";
    }
}
