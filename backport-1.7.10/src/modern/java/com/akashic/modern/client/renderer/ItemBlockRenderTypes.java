package com.akashic.modern.client.renderer;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.client.model.BlockLayers;
import com.akashic.modern.neoforge.client.ChunkRenderTypeSet;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;

/** Camada de desenho dos blocos cujo modelo não declara uma. */
public final class ItemBlockRenderTypes {

    private static final Map<Fluid, RenderType> FLUIDS = new IdentityHashMap<>();

    private ItemBlockRenderTypes() {}

    public static void setRenderLayer(Fluid fluid, RenderType type) {
        FLUIDS.put(fluid, type);
    }

    /** Só a água é translúcida sem ninguém pedir. */
    public static RenderType getRenderLayer(FluidState state) {
        RenderType set = FLUIDS.get(state.getType());
        if (set != null) return set;
        return state.getType()
            .isSame(Fluids.WATER) ? RenderType.translucent() : RenderType.solid();
    }

    public static void setRenderLayer(Block block, RenderType type) {
        BlockLayers.set(block, ChunkLayer.of(type));
    }

    public static RenderType getChunkRenderType(BlockState state) {
        return BlockLayers.get(state.getBlock())
            .renderType();
    }

    public static ChunkRenderTypeSet getRenderLayers(BlockState state) {
        return ChunkRenderTypeSet.of(getChunkRenderType(state));
    }

    /** O tipo para desenhar o bloco como item ou solto em uma tela. */
    public static RenderType getRenderType(BlockState state, boolean cull) {
        return getChunkRenderType(state) == RenderType.translucent() ? Sheets.translucentCullBlockSheet()
            : Sheets.cutoutBlockSheet();
    }
}
