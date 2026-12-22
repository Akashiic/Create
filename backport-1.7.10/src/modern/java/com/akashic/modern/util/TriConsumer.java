package com.akashic.modern.util;

/** Existe no Log4j do jogo moderno, mas não no do 1.7.10. */
@FunctionalInterface
public interface TriConsumer<A, B, C> {

    void accept(A a, B b, C c);
}
