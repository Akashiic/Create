package com.simibubi.create.foundation.blockEntity;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityTicker;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;

public class SmartBlockEntityTicker<T extends ModernBlockEntity> implements BlockEntityTicker<T> {

	@Override
	public void tick(World p_155253_, BlockPos p_155254_, BlockState p_155255_, T p_155256_) {
		if (!p_155256_.hasLevel())
			p_155256_.setLevel(p_155253_);
		((SmartBlockEntity) p_155256_).tick();
	}

}
