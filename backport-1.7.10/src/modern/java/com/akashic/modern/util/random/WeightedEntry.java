package com.akashic.modern.util.random;

/** Algo com um peso para sorteio. */
public interface WeightedEntry {

    int weight();

    record Wrapper<T>(T data, int weight) implements WeightedEntry {}
}
