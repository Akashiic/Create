package com.akashic.modern.neoforged.fml.event.lifecycle;

import com.akashic.modern.neoforged.fml.DeferredWorkQueue;
import com.akashic.modern.neoforged.fml.ModContainer;

/** Disparado logo depois de o mod ser criado, antes dos registros. */
public class FMLConstructModEvent extends ParallelDispatchEvent {

    public FMLConstructModEvent(ModContainer container, DeferredWorkQueue queue) {
        super(container, queue);
    }
}
