package com.akashic.modern.neoforged.fml.event.lifecycle;

import com.akashic.modern.neoforged.fml.DeferredWorkQueue;
import com.akashic.modern.neoforged.fml.ModContainer;

/** Preparação do cliente, depois da comum. Não é disparado em servidor dedicado. */
public class FMLClientSetupEvent extends ParallelDispatchEvent {

    public FMLClientSetupEvent(ModContainer container, DeferredWorkQueue queue) {
        super(container, queue);
    }
}
