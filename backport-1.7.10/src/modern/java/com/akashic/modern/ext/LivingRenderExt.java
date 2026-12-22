package com.akashic.modern.ext;

import net.minecraft.client.model.ModelBase;

/** Acrescentado a {@link net.minecraft.client.renderer.entity.RendererLivingEntity}. */
public interface LivingRenderExt {

    /** Implementado no mixin, porque o campo é protegido. */
    default ModelBase modern$getModel() {
        throw new AssertionError();
    }
}
