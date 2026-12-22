package com.simibubi.create.content.equipment.wrench;

import java.util.Optional;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.FluidPropagator;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.core.Direction.AxisDirection;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.state.BlockState;

public interface IWrenchableWithBracket extends IWrenchable {

	public Optional<ItemStack> removeBracket(IBlockAccess world, BlockPos pos, boolean inOnReplacedContext);

	@Override
	default InteractionResult onWrenched(BlockState state, UseOnContext context) {
		if (tryRemoveBracket(context))
			return InteractionResult.SUCCESS;
		return IWrenchable.super.onWrenched(state, context);
	}

	default boolean tryRemoveBracket(UseOnContext context) {
		World world = context.getLevel();
		BlockPos pos = context.getClickedPos();
		Optional<ItemStack> bracket = removeBracket(world, pos, false);
		BlockState blockState = world.getBlockState(pos);
		if (bracket.isPresent()) {
			EntityPlayer player = context.getPlayer();
			if (!world.isRemote && !player.isCreative())
				player.getInventory().placeItemBackInInventory(bracket.get());
			if (!world.isRemote && AllBlocks.FLUID_PIPE.has(blockState)) {
				Axis preferred = FluidPropagator.getStraightPipeAxis(blockState);
				Direction preferredDirection =
					preferred == null ? Direction.UP : Direction.get(AxisDirection.POSITIVE, preferred);
				BlockState updated = AllBlocks.FLUID_PIPE.get()
					.updateBlockState(blockState, preferredDirection, null, world, pos);
				if (updated != blockState)
					world.setBlockAndUpdate(pos, updated);
			}
			return true;
		}
		return false;
	}

}
