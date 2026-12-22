package com.tterrag.registrate.util.nullness;

import java.util.function.Supplier;

/** Supplier que não aceita nem devolve nulo. */
@FunctionalInterface
public interface NonNullSupplier<T> extends Supplier<T> {

    static <T> NonNullSupplier<T> of(Supplier<T> supplier) {
        return supplier::get;
    }

    static <T> NonNullSupplier<T> lazy(Supplier<T> supplier) {
        return new NonNullSupplier<>() {

            private T value;

            @Override
            public synchronized T get() {
                if (value == null) value = supplier.get();
                return value;
            }
        };
    }
}
