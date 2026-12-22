package com.simibubi.create.foundation.utility.worldWrappers;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.ColorResolver;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.neoforge.client.model.data.ModelData;

public class WrappedBlockAndTintGetter implements com.akashic.modern.world.level.BlockView {
	protected final com.akashic.modern.world.IBlockAccess wrapped;

	public WrappedBlockAndTintGetter(com.akashic.modern.world.IBlockAccess wrapped) {
		this.wrapped = wrapped;
	}

	@Override
	public com.akashic.modern.world.IBlockAccess behind() {
		return wrapped;
	}

	@Override
	public TileEntity getBlockEntity(BlockPos pos) {
		return wrapped.getBlockEntity(pos);
	}

	@Override
	public BlockState getBlockState(BlockPos pos) {
		return wrapped.getBlockState(pos);
	}

	@Override
	public FluidState getFluidState(BlockPos pos) {
		return wrapped.getFluidState(pos);
	}

	@Override
	public float getShade(Direction pDirection, boolean pShade) {
		return wrapped.getShade(pDirection, pShade);
	}

	@Override
	public int getBlockTint(BlockPos pBlockPos, ColorResolver pColorResolver) {
		return wrapped.getBlockTint(pBlockPos, pColorResolver);
	}
	
	@Override
	public ModelData getModelData(BlockPos pPos) {
		return wrapped.getModelData(pPos);
	}
	
}
