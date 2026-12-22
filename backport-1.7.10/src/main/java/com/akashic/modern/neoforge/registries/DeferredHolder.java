package com.akashic.modern.neoforge.registries;

import java.util.Optional;
import java.util.function.Supplier;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.Registry;
import com.akashic.modern.resources.ResourceKey;

/** Referência a um objeto que pode ainda não ter sido registrado. */
public class DeferredHolder<R, T extends R> implements Holder<R>, Supplier<T> {

    private final ResourceKey<R> key;
    private T value;

    protected DeferredHolder(ResourceKey<R> key) {
        this.key = key;
    }

    public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<? extends Registry<R>> registry,
        ResourceLocation name) {
        return new DeferredHolder<>(ResourceKey.create(registry, name));
    }

    /** Liga a referência ao objeto. Chamado por quem o registra. */
    public final void bind(T value) {
        this.value = value;
    }

    @Override
    public T get() {
        if (value == null) throw new NullPointerException(getId() + " ainda não foi registrado");
        return value;
    }

    @Override
    public R value() {
        return get();
    }

    @Override
    public boolean isBound() {
        return value != null;
    }

    public Optional<T> asOptional() {
        return Optional.ofNullable(value);
    }

    public ResourceLocation getId() {
        return key.location();
    }

    public ResourceKey<R> getKey() {
        return key;
    }

    @Override
    public Optional<ResourceKey<R>> unwrapKey() {
        return Optional.of(key);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof DeferredHolder<?, ?> h && h.key == key;
    }

    @Override
    public int hashCode() {
        return key.hashCode();
    }

    @Override
    public String toString() {
        return "DeferredHolder[" + key + "]";
    }
}
