package com.simibubi.create.content.decoration;

import javax.annotation.Nullable;

import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.network.chat.Component;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.ScaffoldingBlockItem;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.item.ItemProperties;

public class MetalScaffoldingBlockItem extends ScaffoldingBlockItem {

	public MetalScaffoldingBlockItem(Block pBlock, ItemProperties pProperties) {
		super(pBlock, pProperties);
	}

	@Nullable
	public BlockPlaceContext updatePlacementContext(BlockPlaceContext pContext) { // TODO replace with placement helper
		BlockPos blockpos = pContext.getClickedPos();
		World level = pContext.getLevel();
		BlockState blockstate = level.getBlockState(blockpos);
		Block block = this.getBlock();
		if (!blockstate.is(block))
			return pContext;

		Direction direction;
		if (pContext.isSecondaryUseActive()) {
			direction = pContext.isInside() ? pContext.getClickedFace()
				.getOpposite() : pContext.getClickedFace();
		} else {
			direction = pContext.getClickedFace() == Direction.UP ? pContext.getHorizontalDirection() : Direction.UP;
		}

		int i = 0;
		BlockPos.MutableBlockPos blockpos$mutableblockpos = blockpos.mutable()
			.move(direction);

		while (i < 7) {
			if (!level.isRemote && !level.isInWorldBounds(blockpos$mutableblockpos)) {
				EntityPlayer player = pContext.getPlayer();
				int j = level.getMaxBuildHeight();
				if (player instanceof EntityPlayerMP sp && blockpos$mutableblockpos.getY() >= j)
					sp.displayClientMessage(Component.translatable("build.tooHigh", j - 1)
						.withStyle(EnumChatFormatting.RED), true);
				break;
			}

			blockstate = level.getBlockState(blockpos$mutableblockpos);
			if (!blockstate.is(this.getBlock())) {
				if (blockstate.canBeReplaced(pContext)) {
					return BlockPlaceContext.at(pContext, blockpos$mutableblockpos, direction);
				}
				break;
			}

			blockpos$mutableblockpos.move(direction);
			if (direction.getAxis()
				.isHorizontal()) {
				++i;
			}
		}

		return null;
	}

}
