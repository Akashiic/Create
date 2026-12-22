package com.akashic.modern.client.resources.model;

import java.util.List;
import java.util.stream.IntStream;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.renderer.RenderType;

/** As dez etapas das rachaduras de um bloco sendo quebrado. */
public final class ModelBakery {

    public static final List<ResourceLocation> BREAKING_LOCATIONS = IntStream.range(0, 10)
        .mapToObj(i -> new ResourceLocation("textures/blocks/destroy_stage_" + i + ".png"))
        .toList();
    public static final List<RenderType> DESTROY_TYPES = BREAKING_LOCATIONS.stream()
        .map(RenderType::crumbling)
        .toList();

    private ModelBakery() {}
}
