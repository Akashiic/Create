package com.akashic.modern.client.renderer.entity;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.model.EntityModel;

/** Quem tem camadas para desenhar por cima do seu modelo. */
public interface RenderLayerParent<T extends Entity, M extends EntityModel<T>> {

    M getModel();

    ResourceLocation getTextureLocation(T entity);
}
