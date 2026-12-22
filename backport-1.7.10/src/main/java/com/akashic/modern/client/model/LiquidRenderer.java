package com.akashic.modern.client.model;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.ForgeHooksClient;

import com.akashic.modern.client.renderer.ItemBlockRenderTypes;
import com.akashic.modern.client.renderer.block.LiquidBlockRenderer;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.material.FluidState;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;

/** Desenha os blocos de fluido do port nos pedaços do mundo. */
public final class LiquidRenderer implements ISimpleBlockRenderingHandler {

    private final int id;

    public LiquidRenderer(int id) {
        this.id = id;
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess level, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        BlockPos pos = new BlockPos(x, y, z);
        FluidState state = level.getFluidState(pos);
        boolean translucent = ItemBlockRenderTypes.getRenderLayer(state)
            .isTranslucent();
        int pass = ForgeHooksClient.getWorldRenderPass();
        if (pass >= 0 && pass != (translucent ? 1 : 0)) return false;
        Tessellator t = SmoothLight.tessellator();
        SmoothLight.quad(t, false, true);
        boolean drawn = LiquidBlockRenderer.render(level, pos, state, (vx, vy, vz, red, green, blue, alpha, u, v, light) -> {
            t.setBrightness(light);
            t.setColorRGBA_F(red, green, blue, translucent ? alpha : 1);
            t.addVertexWithUV(x + vx, y + vy, z + vz, u, v);
        });
        SmoothLight.reset(t);
        return drawn;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {}

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return id;
    }
}
