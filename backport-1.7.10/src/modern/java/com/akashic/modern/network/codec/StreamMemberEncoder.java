package com.akashic.modern.network.codec;

@FunctionalInterface
public interface StreamMemberEncoder<O, T> {

    void encode(T value, O buffer);
}
