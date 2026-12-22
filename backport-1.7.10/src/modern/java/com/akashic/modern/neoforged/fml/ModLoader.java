package com.akashic.modern.neoforged.fml;

import java.util.List;
import java.util.function.BiFunction;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.bus.api.EventPriority;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.neoforged.fml.event.lifecycle.ParallelDispatchEvent;

/** Entrega os eventos do carregamento a todos os mods da camada moderna. */
public final class ModLoader {

    private ModLoader() {}

    /** Entrega o evento a todos os mods, uma prioridade por vez: a mais alta de todos vem antes da seguinte de algum. */
    public static <T extends Event & IModBusEvent> void postEvent(T event) {
        List<ModContainer> mods = ModList.get()
            .modern();
        for (EventPriority phase : EventPriority.values())
            for (ModContainer mod : mods) mod.acceptEvent(phase, event);
    }

    public static <T extends Event & IModBusEvent> T postEventWithReturn(T event) {
        postEvent(event);
        return event;
    }

    /** Entrega a cada mod um evento próprio e depois faz o trabalho que eles adiaram. */
    public static <T extends ParallelDispatchEvent> void dispatchParallelEvent(String stage,
        BiFunction<ModContainer, DeferredWorkQueue, T> factory) {
        DeferredWorkQueue queue = new DeferredWorkQueue(stage);
        for (ModContainer mod : ModList.get()
            .modern()) mod.acceptEvent(factory.apply(mod, queue));
        queue.runTasks();
    }
}
