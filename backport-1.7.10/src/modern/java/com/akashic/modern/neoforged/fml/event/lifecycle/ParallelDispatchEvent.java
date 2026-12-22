package com.akashic.modern.neoforged.fml.event.lifecycle;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import com.akashic.modern.neoforged.fml.DeferredWorkQueue;
import com.akashic.modern.neoforged.fml.ModContainer;

/**
 * Etapa que o NeoForge entrega aos mods em paralelo. Aqui eles recebem um de cada vez, mas o trabalho adiado continua a
 * rodar só depois que todos receberam, porque há código que conta com essa ordem.
 */
public abstract class ParallelDispatchEvent extends ModLifecycleEvent {

    private final DeferredWorkQueue queue;

    protected ParallelDispatchEvent(ModContainer container, DeferredWorkQueue queue) {
        super(container);
        this.queue = queue;
    }

    public CompletableFuture<Void> enqueueWork(Runnable work) {
        return queue.enqueueWork(getContainer(), work);
    }

    public <T> CompletableFuture<T> enqueueWork(Supplier<T> work) {
        return queue.enqueueWork(getContainer(), work);
    }
}
