package com.tterrag.registrate.builders;

import net.minecraft.entity.Entity;

import com.akashic.modern.client.renderer.entity.EntityRenderer;
import com.akashic.modern.client.renderer.entity.EntityRendererProvider;
import com.akashic.modern.client.renderer.entity.EntityRenderers;
import com.akashic.modern.world.entity.EntityType;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

/** Parte do construtor de entidades que só existe no cliente. */
final class ClientEntityProperties {

    private ClientEntityProperties() {}

    static <T extends Entity> void setRenderer(EntityType<T> type,
        NonNullSupplier<NonNullFunction<EntityRendererProvider.Context, EntityRenderer<? super T>>> renderer) {
        EntityRenderers.register(
            type,
            context -> renderer.get()
                .apply(context));
    }
}
