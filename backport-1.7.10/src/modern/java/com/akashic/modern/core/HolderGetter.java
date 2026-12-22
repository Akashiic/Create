package com.akashic.modern.core;

import java.util.Optional;

import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.tags.TagKey;

/** Procura objetos de um registro pela chave. */
public interface HolderGetter<T> {

    Optional<Holder.Reference<T>> get(ResourceKey<T> key);

    default Holder.Reference<T> getOrThrow(ResourceKey<T> key) {
        return get(key).orElseThrow(() -> new IllegalStateException("Não registrado: " + key));
    }

    default HolderSet<T> getOrThrow(TagKey<T> tag) {
        return HolderSet.tag(tag);
    }

    interface Provider {

        <T> Optional<? extends HolderGetter<T>> lookup(ResourceKey<? extends Registry<? extends T>> registry);

        default <T> HolderGetter<T> lookupOrThrow(ResourceKey<? extends Registry<? extends T>> registry) {
            return this.<T>lookup(registry)
                .orElseThrow(() -> new IllegalStateException("Registro desconhecido: " + registry));
        }
    }
}
