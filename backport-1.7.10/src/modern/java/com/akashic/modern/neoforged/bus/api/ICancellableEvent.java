package com.akashic.modern.neoforged.bus.api;

/** Evento que um ouvinte pode cancelar. Só pode ser implementado por subclasses de {@link Event}. */
public interface ICancellableEvent {

    default void setCanceled(boolean canceled) {
        ((Event) this).canceled = canceled;
    }

    default boolean isCanceled() {
        return ((Event) this).canceled;
    }
}
