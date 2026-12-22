package com.tterrag.registrate.util.entry;

import com.akashic.modern.core.Registry;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.resources.ResourceKey;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

/** Objeto declarado por um registrate. */
public class RegistryEntry<R, S extends R> extends DeferredHolder<R, S> implements NonNullSupplier<S> {

    private final AbstractRegistrate<?> owner;

    public RegistryEntry(AbstractRegistrate<?> owner, ResourceKey<R> key) {
        super(key);
        this.owner = owner;
    }

    /** Outro objeto com o mesmo nome, em outro registro (o item de um bloco, por exemplo). */
    public <X, Y extends X> RegistryEntry<X, Y> getSibling(ResourceKey<? extends Registry<X>> registry) {
        return owner.get(getId().getResourcePath(), registry);
    }

    public boolean is(Object value) {
        return isBound() && get() == value;
    }
}
