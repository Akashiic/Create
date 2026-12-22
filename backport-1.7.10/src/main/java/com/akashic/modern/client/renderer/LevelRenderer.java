package com.akashic.modern.client.renderer;

import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

public final class LevelRenderer {

    private LevelRenderer() {}

    /** Luz na posição, no formato de {@link LightTexture}. */
    public static int getLightColor(IBlockAccess level, BlockPos pos) {
        return level.getLightBrightnessForSkyBlocks(pos.getX(), pos.getY(), pos.getZ(), 0);
    }

    public static int getLightColor(IBlockAccess level, BlockState state, BlockPos pos) {
        return state.getBlock()
            .getMixedBrightnessForBlock(level, pos.getX(), pos.getY(), pos.getZ());
    }
}
