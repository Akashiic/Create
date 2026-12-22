package com.akashic.modern.ext;

import net.minecraft.client.model.TexturedQuad;

/** Acrescentado a {@link net.minecraft.client.model.ModelBox}. */
public interface ModelBoxExt {

    /** As seis faces. Implementado no mixin, porque o campo é privado. */
    default TexturedQuad[] modern$quads() {
        throw new AssertionError();
    }
}
