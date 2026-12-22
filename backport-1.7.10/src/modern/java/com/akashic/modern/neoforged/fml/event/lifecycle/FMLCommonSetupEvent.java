package com.akashic.modern.neoforged.fml.event.lifecycle;

import com.akashic.modern.neoforged.fml.DeferredWorkQueue;
import com.akashic.modern.neoforged.fml.ModContainer;

/** Preparação comum aos dois lados, com os registros completos e a configuração lida. */
public class FMLCommonSetupEvent extends ParallelDispatchEvent {

    public FMLCommonSetupEvent(ModContainer container, DeferredWorkQueue queue) {
        super(container, queue);
    }
}
