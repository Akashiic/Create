package com.akashic.modern.neoforged.fml;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/** Trabalho que os mods pediram para fazer depois que todos receberam o evento da etapa. */
public final class DeferredWorkQueue {

    private record Task(ModContainer owner, Runnable work) {}

    private final String stage;
    private final Queue<Task> tasks = new ArrayDeque<>();

    public DeferredWorkQueue(String stage) {
        this.stage = stage;
    }

    public CompletableFuture<Void> enqueueWork(ModContainer owner, Runnable work) {
        return enqueueWork(owner, () -> {
            work.run();
            return null;
        });
    }

    public synchronized <T> CompletableFuture<T> enqueueWork(ModContainer owner, Supplier<T> work) {
        CompletableFuture<T> result = new CompletableFuture<>();
        tasks.add(new Task(owner, () -> {
            try {
                result.complete(work.get());
            } catch (Throwable e) {
                result.completeExceptionally(e);
                throw e;
            }
        }));
        return result;
    }

    /** Faz tudo, inclusive o que for pedido no caminho. O primeiro erro interrompe o carregamento. */
    void runTasks() {
        ModLoadingContext context = ModLoadingContext.get();
        while (true) {
            Task task;
            synchronized (this) {
                task = tasks.poll();
            }
            if (task == null) return;
            ModContainer before = context.swapActiveContainer(task.owner);
            try {
                task.work.run();
            } catch (Throwable e) {
                throw new IllegalStateException(
                    "O mod " + task.owner.getModId() + " falhou no trabalho adiado da etapa " + stage,
                    e);
            } finally {
                context.swapActiveContainer(before);
            }
        }
    }
}
