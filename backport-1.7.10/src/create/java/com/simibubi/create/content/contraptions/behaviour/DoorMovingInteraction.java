package com.simibubi.create.content.contraptions.behaviour;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlock;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.level.block.DoorBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.DoorHingeSide;
import com.akashic.modern.world.level.block.state.properties.DoubleBlockHalf;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class DoorMovingInteraction extends SimpleBlockMovingInteraction {

	@Override
	protected BlockState handle(EntityPlayer player, Contraption contraption, BlockPos pos, BlockState currentState) {
		if (!(currentState.getBlock() instanceof com.akashic.modern.world.level.block.kind.DoorBlock))
			return currentState;

		boolean trainDoor = currentState.getBlock() instanceof SlidingDoorBlock;
		SoundEvent sound = currentState.getValue(DoorBlock.OPEN) ? trainDoor ? null : SoundEvents.WOODEN_DOOR_CLOSE
			: trainDoor ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.WOODEN_DOOR_OPEN;

		BlockPos otherPos = currentState.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
		StructureBlockInfo info = contraption.getBlocks()
			.get(otherPos);
		if (info != null && info.state().hasProperty(DoorBlock.OPEN)) {
			BlockState newState = info.state().cycle(DoorBlock.OPEN);
			setContraptionBlockData(contraption.entity, otherPos, new StructureBlockInfo(info.pos(), newState, info.nbt()));
		}

		currentState = currentState.cycle(DoorBlock.OPEN);

		if (player != null) {

			if (trainDoor) {
				DoorHingeSide hinge = currentState.getValue(SlidingDoorBlock.HINGE);
				Direction facing = currentState.getValue(SlidingDoorBlock.FACING);
				BlockPos doublePos =
					pos.relative(hinge == DoorHingeSide.LEFT ? facing.getClockWise() : facing.getCounterClockWise());
				StructureBlockInfo doubleInfo = contraption.getBlocks()
					.get(doublePos);
				if (doubleInfo != null && SlidingDoorBlock.isDoubleDoor(currentState, hinge, facing, doubleInfo.state()))
					handlePlayerInteraction(null, InteractionHand.MAIN_HAND, doublePos, contraption.entity);
			}

			float pitch = player.level().random.nextFloat() * 0.1F + 0.9F;
			if (sound != null)
				playSound(player, sound, pitch);
		}

		return currentState;
	}

	@Override
	protected boolean updateColliders() {
		return true;
	}

}
