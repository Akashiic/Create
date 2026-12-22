package com.akashic.modern.util;

import java.util.function.Supplier;

/** Guarda valores calculados uma vez só. Faz o papel do {@code Suppliers} do Guava, que no 1.7.10 não é do Java. */
public final class Suppliers {

    private Suppliers() {}

    public static <T> Supplier<T> memoize(Supplier<? extends T> supplier) {
        return new Memoized<>(supplier);
    }

    private static final class Memoized<T> implements Supplier<T> {

        private Supplier<? extends T> source;
        private T value;

        Memoized(Supplier<? extends T> source) {
            this.source = source;
        }

        @Override
        public synchronized T get() {
            if (source != null) {
                value = source.get();
                source = null;
            }
            return value;
        }
    }
}
