package com.tterrag.registrate.builders;

import com.akashic.modern.core.Registry;
import com.akashic.modern.resources.ResourceKey;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

/**
 * Declaração de um objeto.
 *
 * @param <R> tipo do registro
 * @param <T> tipo do objeto
 * @param <P> quem abriu a declaração
 * @param <S> tipo da própria declaração
 */
public interface Builder<R, T extends R, P, S extends Builder<R, T, P, S>> extends NonNullSupplier<RegistryEntry<R, T>> {

    RegistryEntry<R, T> register();

    AbstractRegistrate<?> getOwner();

    P getParent();

    String getName();

    ResourceKey<? extends Registry<R>> getRegistryKey();

    @Override
    default RegistryEntry<R, T> get() {
        return getOwner().get(getName(), getRegistryKey());
    }

    default T getEntry() {
        return get().get();
    }

    default NonNullSupplier<T> asSupplier() {
        return this::getEntry;
    }

    /** Chama {@code callback} assim que o objeto for registrado. */
    default S onRegister(NonNullConsumer<? super T> callback) {
        getOwner().<R, T>addRegisterCallback(getName(), getRegistryKey(), callback);
        return self();
    }

    /** Chama {@code callback} quando este objeto e tudo de {@code dependency} já tiverem sido registrados. */
    default <OR> S onRegisterAfter(ResourceKey<? extends Registry<OR>> dependency,
        NonNullConsumer<? super T> callback) {
        return onRegister(entry -> getOwner().addRegisterCallback(dependency, () -> callback.accept(entry)));
    }

    @SuppressWarnings("unchecked")
    default <R2, T2 extends R2, P2, S2 extends Builder<R2, T2, P2, S2>> S2 transform(NonNullFunction<S, S2> func) {
        return func.apply(self());
    }

    /** Termina a declaração e volta para quem a abriu. */
    default P build() {
        register();
        return getParent();
    }

    @SuppressWarnings("unchecked")
    default S self() {
        return (S) this;
    }
}
