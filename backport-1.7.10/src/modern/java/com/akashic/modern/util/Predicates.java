package com.akashic.modern.util;

import java.util.function.Predicate;

/** O {@code Predicates} do Guava. No Guava do 1.7.10 ele ainda não devolve predicados do Java. */
public final class Predicates {

    private Predicates() {}

    public static <T> Predicate<T> alwaysTrue() {
        return value -> true;
    }

    public static <T> Predicate<T> alwaysFalse() {
        return value -> false;
    }

    public static <T> Predicate<T> not(Predicate<T> predicate) {
        return value -> !predicate.test(value);
    }

    public static <T> Predicate<T> or(Predicate<? super T> first, Predicate<? super T> second) {
        return value -> first.test(value) || second.test(value);
    }
}
