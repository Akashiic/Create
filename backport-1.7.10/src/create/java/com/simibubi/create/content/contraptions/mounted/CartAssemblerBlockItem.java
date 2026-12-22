package com.simibubi.create.content.contraptions.mounted;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.redstone.rail.ControllerRailBlock;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.AxisDirection;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.BlockItem;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.BaseRailBlock;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.RailShape;
import com.akashic.modern.world.item.ItemProperties;

public class CartAssemblerBlockItem extends BlockItem {

	public CartAssemblerBlockItem(Block block, ItemProperties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (tryPlaceAssembler(context)) {
			context.getLevel()
				.playSound(null, context.getClickedPos(), SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1, 1);
			return InteractionResult.SUCCESS;
		}
		return super.useOn(context);
	}

	public boolean tryPlaceAssembler(UseOnContext context) {
		BlockPos pos = context.getClickedPos();
		World world = context.getLevel();
		BlockState state = world.getBlockState(pos);
		Block block = state.getBlock();
		EntityPlayer player = context.getPlayer();

		if (player == null)
			return false;
		if (!(block instanceof com.akashic.modern.world.level.block.kind.BaseRailBlock)) {
			CreateLang.translate("block.cart_assembler.invalid")
				.sendStatus(player);
			return false;
		}

		RailShape shape = ((com.akashic.modern.world.level.block.kind.BaseRailBlock) block).getRailDirection(state, world, pos, null);
		if (shape != RailShape.EAST_WEST && shape != RailShape.NORTH_SOUTH)
			return false;

		BlockState newState = AllBlocks.CART_ASSEMBLER.getDefaultState()
			.setValue(CartAssemblerBlock.RAIL_SHAPE, shape);
		CartAssembleRailType newType = null;
		for (CartAssembleRailType type : CartAssembleRailType.values())
			if (type.matches(state))
				newType = type;
		if (newType == null)
			return false;
		if (world.isRemote)
			return true;

		newState = newState.setValue(CartAssemblerBlock.RAIL_TYPE, newType);
		if (state.hasProperty(ControllerRailBlock.BACKWARDS))
			newState = newState.setValue(CartAssemblerBlock.BACKWARDS, state.getValue(ControllerRailBlock.BACKWARDS));
		else {
			Direction direction = player.getMotionDirection();
			newState =
				newState.setValue(CartAssemblerBlock.BACKWARDS, direction.getAxisDirection() == AxisDirection.POSITIVE);
		}

		world.setBlockAndUpdate(pos, newState);
		if (!player.isCreative())
			context.getItemInHand()
				.shrink(1);

		AdvancementBehaviour.setPlacedBy(world, pos, player);
		return true;
	}
}
