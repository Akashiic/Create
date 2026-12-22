package com.akashic.modern.neoforged.bus.api;

/** Base dos eventos do jogo moderno. Os do Forge 1.7.10 têm outra base e chegam aqui pelas pontes. */
public abstract class Event {

    /** Só tem efeito em quem implementa {@link ICancellableEvent}. */
    boolean canceled;
}
