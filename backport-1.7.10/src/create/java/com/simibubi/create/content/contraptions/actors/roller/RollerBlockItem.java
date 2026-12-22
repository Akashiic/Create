package com.simibubi.create.content.contraptions.actors.roller;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.item.BlockItem;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.level.block.BlockLogic;

public class RollerBlockItem extends BlockItem {

	public RollerBlockItem(Block pBlock, ItemProperties pProperties) {
		super(pBlock, pProperties);
	}

	@Override
	public InteractionResult place(BlockPlaceContext ctx) {
		BlockPos clickedPos = ctx.getClickedPos();
		World level = ctx.getLevel();
		BlockState blockStateBelow = level.getBlockState(clickedPos.below());
		if (!BlockLogic.isFaceFull(blockStateBelow.getCollisionShape(level, clickedPos.below()), Direction.UP))
			return super.place(ctx);
		Direction clickedFace = ctx.getClickedFace();
		return super.place(BlockPlaceContext.at(ctx, clickedPos.relative(Direction.UP), clickedFace));
	}

}
