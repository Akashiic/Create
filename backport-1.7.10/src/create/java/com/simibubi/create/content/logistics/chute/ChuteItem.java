package com.simibubi.create.content.logistics.chute;

import com.simibubi.create.foundation.block.ProperWaterloggedBlock;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.item.BlockItem;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.item.ItemProperties;

public class ChuteItem extends BlockItem {

	public ChuteItem(Block p_i48527_1_, ItemProperties p_i48527_2_) {
		super(p_i48527_1_, p_i48527_2_);
	}

	@Override
	public InteractionResult place(BlockPlaceContext context) {
		Direction face = context.getClickedFace();
		BlockPos placedOnPos = context.getClickedPos()
			.relative(face.getOpposite());
		World world = context.getLevel();
		BlockState placedOnState = world.getBlockState(placedOnPos);

		if (!AbstractChuteBlock.isChute(placedOnState) || context.isSecondaryUseActive())
			return super.place(context);
		if (face.getAxis()
			.isVertical())
			return super.place(context);

		BlockPos correctPos = context.getClickedPos()
			.above();

		BlockState blockState = world.getBlockState(correctPos);
		if (blockState.canBeReplaced())
			context = BlockPlaceContext.at(context, correctPos, face);
		else {
			if (!(blockState.getBlock() instanceof ChuteBlock block) || world.isRemote)
				return InteractionResult.FAIL;
			if (block.getFacing(blockState) == Direction.DOWN) {
				world.setBlockAndUpdate(correctPos,
					ProperWaterloggedBlock.withWater(world,
						block.updateChuteState(blockState.setValue(ChuteBlock.FACING, face),
							world.getBlockState(correctPos.above()), world, correctPos),
						correctPos));
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.FAIL;
		}

		return super.place(context);
	}

}
