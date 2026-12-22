package com.akashic.modern.network.syncher;

/** Chave de um valor sincronizado. O número vale dentro da classe que o declarou e das que herdam dela. */
public record EntityDataAccessor<T>(int id, EntityDataSerializer<T> serializer) {

    @Override
    public boolean equals(Object other) {
        return other instanceof EntityDataAccessor<?> a && a.id == id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}
