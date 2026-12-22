package com.tterrag.registrate.builders;

import java.util.function.Supplier;

import net.minecraft.block.Block;

import com.akashic.modern.client.model.BlockLayers;
import com.akashic.modern.client.renderer.ChunkLayer;
import com.akashic.modern.client.renderer.RenderType;

/** Parte da declaração de blocos que só pode ser carregada no cliente. */
final class ClientBlockProperties {

    private ClientBlockProperties() {}

    static void setLayer(Block block, Supplier<Supplier<RenderType>> layer) {
        BlockLayers.set(
            block,
            ChunkLayer.of(
                layer.get()
                    .get()));
    }
}
