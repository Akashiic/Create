package com.akashic.modern.ext;

/** Acesso ao que é privado no {@code EntityRenderer} do 1.7.10. */
public interface GameRendererExt {

    /** Implementado no mixin, porque o método é privado. */
    default float modern$getFov(float partialTicks, boolean useSetting) {
        throw new AssertionError();
    }
}
