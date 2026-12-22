package com.tterrag.registrate.builders;

import java.util.function.Supplier;

import net.minecraft.block.Block;

import com.akashic.modern.client.color.block.BlockColor;
import com.akashic.modern.client.color.block.BlockColors;
import com.akashic.modern.client.model.BlockLayers;
import com.akashic.modern.client.renderer.ChunkLayer;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.neoforge.client.extensions.common.IClientBlockExtensions;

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

    static void setColor(Block block, Supplier<Supplier<BlockColor>> color) {
        BlockColors.INSTANCE.register(
            color.get()
                .get(),
            block);
    }

    static void setExtension(Block block, Supplier<Supplier<IClientBlockExtensions>> extension) {
        IClientBlockExtensions.register(
            extension.get()
                .get(),
            block);
    }
}
