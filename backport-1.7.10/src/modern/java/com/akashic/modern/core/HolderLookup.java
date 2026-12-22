package com.akashic.modern.core;

import java.util.Optional;
import java.util.stream.Stream;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.nbt.NbtOps;
import com.akashic.modern.resources.ResourceKey;
import com.mojang.serialization.DynamicOps;

/** Vista de leitura de um registro. No 1.7.10 todos são fixos, então ela só repassa ao {@link Registry}. */
public interface HolderLookup<T> extends HolderGetter<T> {

    Stream<Holder.Reference<T>> listElements();

    default Stream<ResourceKey<T>> listElementIds() {
        return listElements().map(Holder.Reference::key);
    }

    interface RegistryLookup<T> extends HolderLookup<T> {

        ResourceKey<? extends Registry<? extends T>> key();
    }

    /** Conjunto de registros. O port só tem um, {@link #GLOBAL}. */
    interface Provider extends HolderGetter.Provider {

        Provider GLOBAL = new Provider() {};

        @Override
        @SuppressWarnings("unchecked")
        default <T> Optional<RegistryLookup<T>> lookup(ResourceKey<? extends Registry<? extends T>> registry) {
            return Optional.of(BuiltInRegistries.get((ResourceKey<Registry<T>>) registry)
                .asLookup());
        }

        @Override
        default <T> RegistryLookup<T> lookupOrThrow(ResourceKey<? extends Registry<? extends T>> registry) {
            return this.<T>lookup(registry)
                .orElseThrow();
        }

        default <V> DynamicOps<V> createSerializationContext(DynamicOps<V> ops) {
            return ops;
        }
    }
}
