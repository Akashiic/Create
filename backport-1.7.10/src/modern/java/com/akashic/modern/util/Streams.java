package com.akashic.modern.util;

import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/** O que a guava do 1.7.10 ainda não tem. */
public final class Streams {

    private Streams() {}

    public static <T> Stream<T> stream(Iterable<T> values) {
        return StreamSupport.stream(values.spliterator(), false);
    }

    @SafeVarargs
    public static <T> Stream<T> concat(Stream<? extends T>... parts) {
        return Stream.of(parts)
            .flatMap(part -> part);
    }
}
