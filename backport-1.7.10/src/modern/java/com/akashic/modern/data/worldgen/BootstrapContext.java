package com.akashic.modern.data.worldgen;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.HolderGetter;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.resources.ResourceKey;

/**
 * Onde o código declara conteúdo que no jogo moderno vira arquivo de dados. No port a declaração roda na carga e vai
 * direto para o registro.
 */
public interface BootstrapContext<T> {

    Holder.Reference<T> register(ResourceKey<T> key, T value);

    default <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> registry) {
        @SuppressWarnings("unchecked")
        ResourceKey<Registry<S>> key = (ResourceKey<Registry<S>>) registry;
        return BuiltInRegistries.get(key)
            .asLookup();
    }

    static <T> BootstrapContext<T> into(ResourceKey<Registry<T>> registry) {
        return (key, value) -> {
            Registry.register(BuiltInRegistries.get(registry), key, value);
            return new Holder.Reference<>(key, value);
        };
    }
}
