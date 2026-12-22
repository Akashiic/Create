package com.akashic.modern.client.model;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.BlockView;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.gtnewhorizon.gtnhlib.client.renderer.CapturingTessellator;
import com.gtnewhorizon.gtnhlib.client.renderer.TessellatorManager;
import com.gtnewhorizon.gtnhlib.client.renderer.cel.model.quad.ModelQuadViewMutable;

/** Desenha um líquido fora do chunk com o próprio desenho do 1.7.10, para sair igual ao do mundo. */
public final class LiquidMesh {

    private LiquidMesh() {}

    public static void render(BlockPos pos, IBlockAccess level, VertexConsumer consumer, BlockState state,
        FluidState fluid) {
        Block block = fluid.createLegacyBlock()
            .getBlock();
        CapturingTessellator tessellator = TessellatorManager.startCapturingAndGet();
        try {
            tessellator.startDrawingQuads();
            RenderBlocks renderer = new RenderBlocks(new LiquidsOnly(level));
            renderer.setRenderBoundsFromBlock(block);
            renderer.renderBlockByRenderType(block, pos.getX(), pos.getY(), pos.getZ());
        } finally {
            write(TessellatorManager.stopCapturingToPooledQuads(), pos, consumer);
            tessellator.clearQuads();
        }
    }

    private static void write(List<ModelQuadViewMutable> quads, BlockPos pos, VertexConsumer consumer) {
        int x = (pos.getX() & 15) - pos.getX(), y = (pos.getY() & 15) - pos.getY(), z = (pos.getZ() & 15) - pos.getZ();
        for (ModelQuadViewMutable quad : quads) for (int i = 0; i < 4; i++) {
            int abgr = quad.getColor(i);
            int normal = quad.getComputedFaceNormal();
            consumer.addVertex(quad.getX(i) + x, quad.getY(i) + y, quad.getZ(i) + z)
                .setColor(abgr & 255, abgr >> 8 & 255, abgr >> 16 & 255, abgr >>> 24)
                .setUv(quad.getTexU(i), quad.getTexV(i))
                .setLight(quad.getLight(i))
                .setNormal((byte) normal / 127F, (byte) (normal >> 8) / 127F, (byte) (normal >> 16) / 127F);
        }
    }

    /** Mostra os blocos alagados como a água dentro deles, para a superfície continuar por eles. */
    private record LiquidsOnly(IBlockAccess behind) implements BlockView {

        @Override
        public BlockState getBlockState(BlockPos pos) {
            BlockState state = behind.getBlockState(pos);
            FluidState fluid = state.getFluidState();
            return fluid.isEmpty() ? state : fluid.createLegacyBlock();
        }

        @Override
        public TileEntity getBlockEntity(BlockPos pos) {
            return behind.getBlockEntity(pos);
        }
    }
}
