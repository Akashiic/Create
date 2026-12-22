package com.tterrag.registrate.builders;

import com.akashic.modern.core.Registry;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.resources.ResourceKey;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

/** Recebe o objeto quando a declaração dele termina. */
@FunctionalInterface
public interface BuilderCallback {

    <R, T extends R> RegistryEntry<R, T> accept(String name, ResourceKey<? extends Registry<R>> type,
        Builder<R, T, ?, ?> builder, NonNullSupplier<? extends T> factory,
        NonNullFunction<DeferredHolder<R, T>, ? extends RegistryEntry<R, T>> entryFactory);
}
