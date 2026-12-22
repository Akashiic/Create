package com.akashic.modern.core;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.resources.ResourceKey;

/** Acesso aos registros a partir de um mundo. */
public interface RegistryAccess extends HolderLookup.Provider {

    Frozen GLOBAL = new Frozen() {};
    Frozen EMPTY = GLOBAL;

    default <T> Registry<T> registryOrThrow(ResourceKey<? extends Registry<T>> key) {
        return BuiltInRegistries.get(key);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    default <T> Holder<T> holderOrThrow(ResourceKey<T> key) {
        Registry<T> registry = (Registry<T>) BuiltInRegistries.get((ResourceKey) ResourceKey.createRegistryKey(key.registry()));
        return registry.getHolderOrThrow(key);
    }

    interface Frozen extends RegistryAccess {}
}
