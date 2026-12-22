package com.akashic.modern.neoforged.fml.event.lifecycle;

import com.akashic.modern.neoforged.fml.DeferredWorkQueue;
import com.akashic.modern.neoforged.fml.ModContainer;

/** Última etapa do carregamento. */
public class FMLLoadCompleteEvent extends ParallelDispatchEvent {

    public FMLLoadCompleteEvent(ModContainer container, DeferredWorkQueue queue) {
        super(container, queue);
    }
}
