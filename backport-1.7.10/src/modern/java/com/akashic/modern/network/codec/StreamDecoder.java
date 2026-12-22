package com.akashic.modern.network.codec;

@FunctionalInterface
public interface StreamDecoder<I, T> {

    T decode(I buffer);
}
