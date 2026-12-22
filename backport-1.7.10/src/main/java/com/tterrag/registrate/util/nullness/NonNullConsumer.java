package com.tterrag.registrate.util.nullness;

import java.util.function.Consumer;

/** Consumer que não aceita nem devolve nulo. */
@FunctionalInterface
public interface NonNullConsumer<T> extends Consumer<T> {

    default NonNullConsumer<T> andThen(NonNullConsumer<? super T> after) {
        return t -> {
            accept(t);
            after.accept(t);
        };
    }

    static <T> NonNullConsumer<T> noop() {
        return t -> {};
    }
}
