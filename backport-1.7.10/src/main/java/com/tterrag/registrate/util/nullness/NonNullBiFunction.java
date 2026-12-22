package com.tterrag.registrate.util.nullness;

import java.util.function.BiFunction;

/** BiFunction que não aceita nem devolve nulo. */
@FunctionalInterface
public interface NonNullBiFunction<T, U, R> extends BiFunction<T, U, R> {}
