package com.akashic.modern.client.model;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;

import com.akashic.modern.client.renderer.ChunkLayer;

/** Camada de desenho de cada bloco, usada pelas partes de modelo que não declaram a sua. */
public final class BlockLayers {

    private static final Map<Block, ChunkLayer> LAYERS = new IdentityHashMap<>();

    private BlockLayers() {}

    public static void set(Block block, ChunkLayer layer) {
        LAYERS.put(block, layer);
    }

    public static ChunkLayer get(Block block) {
        return LAYERS.getOrDefault(block, ChunkLayer.SOLID);
    }
}
