package com.simibubi.create.content.decoration.copycat;

import java.util.function.Predicate;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.ColorResolver;
import com.akashic.modern.world.level.block.Blocks;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.neoforge.client.model.data.ModelData;

public class FilteredBlockAndTintGetter implements com.akashic.modern.world.level.BlockView {

	private com.akashic.modern.world.IBlockAccess wrapped;
	private Predicate<BlockPos> filter;

	public FilteredBlockAndTintGetter(com.akashic.modern.world.IBlockAccess wrapped, Predicate<BlockPos> filter) {
		this.wrapped = wrapped;
		this.filter = filter;
	}

	@Override
	public com.akashic.modern.world.IBlockAccess behind() {
		return wrapped;
	}

	@Override
	public TileEntity getBlockEntity(BlockPos pPos) {
		return filter.test(pPos) ? wrapped.getBlockEntity(pPos) : null;
	}

	@Override
	public BlockState getBlockState(BlockPos pPos) {
		return filter.test(pPos) ? wrapped.getBlockState(pPos) : Blocks.AIR.defaultBlockState();
	}

	@Override
	public FluidState getFluidState(BlockPos pPos) {
		return filter.test(pPos) ? wrapped.getFluidState(pPos) : Fluids.EMPTY.defaultFluidState();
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
		return filter.test(pPos) ? wrapped.getModelData(pPos) : ModelData.EMPTY;
	}

}
