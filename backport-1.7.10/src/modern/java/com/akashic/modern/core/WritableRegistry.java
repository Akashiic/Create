package com.akashic.modern.core;

import com.akashic.modern.resources.ResourceKey;

/** Registro que aceita objetos novos pela chave. */
public interface WritableRegistry<T> extends Registry<T> {

    default Holder.Reference<T> register(ResourceKey<T> key, T value, RegistrationInfo info) {
        add(key.location(), value);
        return getHolder(key).orElseThrow();
    }

    default boolean isEmpty() {
        return size() == 0;
    }
}
