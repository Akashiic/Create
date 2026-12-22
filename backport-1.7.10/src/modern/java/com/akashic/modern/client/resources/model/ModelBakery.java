package com.akashic.modern.client.resources.model;

import java.util.List;
import java.util.stream.IntStream;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.renderer.RenderType;

/** O que o Create usa da montagem de modelos: as rachaduras, da menor à maior. */
public final class ModelBakery {

    public static final List<RenderType> DESTROY_TYPES = IntStream.range(0, 10)
        .mapToObj(i -> RenderType.crumbling(new ResourceLocation("textures/blocks/destroy_stage_" + i + ".png")))
        .toList();

    private ModelBakery() {}
}
