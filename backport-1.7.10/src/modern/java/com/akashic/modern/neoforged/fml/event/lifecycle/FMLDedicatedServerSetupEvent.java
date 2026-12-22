package com.akashic.modern.neoforged.fml.event.lifecycle;

import com.akashic.modern.neoforged.fml.DeferredWorkQueue;
import com.akashic.modern.neoforged.fml.ModContainer;

/** Preparação do servidor dedicado, depois da comum. Não é disparado no cliente. */
public class FMLDedicatedServerSetupEvent extends ParallelDispatchEvent {

    public FMLDedicatedServerSetupEvent(ModContainer container, DeferredWorkQueue queue) {
        super(container, queue);
    }
}
