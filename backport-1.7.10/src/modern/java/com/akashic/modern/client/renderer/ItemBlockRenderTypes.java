package com.akashic.modern.client.renderer;

import net.minecraft.block.Block;

import com.akashic.modern.client.model.BlockLayers;
import com.akashic.modern.neoforge.client.ChunkRenderTypeSet;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;

/** Camada de desenho dos blocos cujo modelo não declara uma. */
public final class ItemBlockRenderTypes {

    private ItemBlockRenderTypes() {}

    public static void setRenderLayer(Block block, RenderType type) {
        BlockLayers.set(block, ChunkLayer.of(type));
    }

    public static RenderType getChunkRenderType(BlockState state) {
        return BlockLayers.get(state.getBlock())
            .renderType();
    }

    /** A camada de um líquido é a que o bloco dele usa no mundo. */
    public static RenderType getRenderLayer(FluidState state) {
        Block block = state.createLegacyBlock()
            .getBlock();
        return block.getRenderBlockPass() == 1 ? RenderType.translucent() : RenderType.solid();
    }

    public static ChunkRenderTypeSet getRenderLayers(BlockState state) {
        return ChunkRenderTypeSet.of(getChunkRenderType(state));
    }

    public static RenderType getRenderLayer(FluidState state) {
        Block block = state.createLegacyBlock()
            .getBlock();
        return block.getRenderBlockPass() == 1 ? RenderType.translucent() : RenderType.solid();
    }

    /** O tipo para desenhar o bloco como item ou solto em uma tela. */
    public static RenderType getRenderType(BlockState state, boolean cull) {
        return getChunkRenderType(state) == RenderType.translucent() ? Sheets.translucentCullBlockSheet()
            : Sheets.cutoutBlockSheet();
    }
}
