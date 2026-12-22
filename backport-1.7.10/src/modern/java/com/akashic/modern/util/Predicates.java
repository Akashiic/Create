package com.akashic.modern.util;

import java.util.function.Predicate;

/** Condições prontas. As da Guava do 1.7.10 não servem onde o Java espera um {@link Predicate} dele. */
public final class Predicates {

    private Predicates() {}

    public static <T> Predicate<T> alwaysTrue() {
        return value -> true;
    }

    public static <T> Predicate<T> alwaysFalse() {
        return value -> false;
    }

    public static <T> Predicate<T> not(Predicate<T> predicate) {
        return predicate.negate();
    }

    public static <T> Predicate<T> or(Predicate<? super T> first, Predicate<? super T> second) {
        return value -> first.test(value) || second.test(value);
    }
}
