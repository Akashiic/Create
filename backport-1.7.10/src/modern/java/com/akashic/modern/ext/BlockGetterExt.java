package com.akashic.modern.ext;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.WaterBridge;

/** Métodos do jogo moderno acrescentados a {@link IBlockAccess}. */
public interface BlockGetterExt {

    default BlockState getBlockState(BlockPos pos) {
        IBlockAccess self = (IBlockAccess) this;
        Block block = self.getBlock(pos.getX(), pos.getY(), pos.getZ());
        int meta = self.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ());
        if (block instanceof ModernBlock modern && modern.getStateDefinition().isWaterloggable())
            return modern.getStateDefinition().get(meta, WaterBridge.get().isWaterlogged(self, pos));
        return BlockState.of(block, meta);
    }

    default FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    default TileEntity getBlockEntity(BlockPos pos) {
        return ((IBlockAccess) this).getTileEntity(pos.getX(), pos.getY(), pos.getZ());
    }

    default boolean isEmptyBlock(BlockPos pos) {
        return ((IBlockAccess) this).isAirBlock(pos.getX(), pos.getY(), pos.getZ());
    }
}
