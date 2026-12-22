package com.tterrag.registrate.util.nullness;

/** Função de um tipo nele mesmo que não aceita nem devolve nulo. */
@FunctionalInterface
public interface NonNullUnaryOperator<T> extends NonNullFunction<T, T> {

    static <T> NonNullUnaryOperator<T> identity() {
        return t -> t;
    }

    default NonNullUnaryOperator<T> andThen(NonNullUnaryOperator<T> after) {
        return t -> after.apply(apply(t));
    }
}
