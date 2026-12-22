package com.akashic.modern.ext;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** Acrescentado a {@link net.minecraft.client.renderer.entity.Render}. */
public interface RenderExt {

    /** Implementado no mixin, porque o método é protegido. */
    default ResourceLocation modern$getTexture(Entity entity) {
        throw new AssertionError();
    }
}
