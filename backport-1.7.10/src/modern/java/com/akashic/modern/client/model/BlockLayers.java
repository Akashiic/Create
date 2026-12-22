package com.akashic.modern.client.model;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;

import com.akashic.modern.client.renderer.ChunkLayer;
import com.akashic.modern.world.level.block.ModernBlock;

/** Camada de desenho de cada bloco, usada pelas partes de modelo que não declaram a sua. */
public final class BlockLayers {

    private static final Map<Block, ChunkLayer> LAYERS = new IdentityHashMap<>();

    private BlockLayers() {}

    public static void set(Block block, ChunkLayer layer) {
        LAYERS.put(block, layer);
    }

    public static ChunkLayer get(Block block) {
        ChunkLayer layer = LAYERS.get(block);
        if (layer != null) return layer;
        if (block instanceof ModernBlock) return ChunkLayer.SOLID;
        // Nos blocos do próprio 1.7.10 todas as partes opacas podem ter furos.
        return block.getRenderBlockPass() == 1 ? ChunkLayer.TRANSLUCENT : ChunkLayer.CUTOUT;
    }
}
