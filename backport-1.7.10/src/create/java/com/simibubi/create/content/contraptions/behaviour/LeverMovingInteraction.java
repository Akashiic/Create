package com.simibubi.create.content.contraptions.behaviour;

import com.simibubi.create.content.contraptions.Contraption;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.sounds.SoundEvents;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.level.block.LeverBlock;
import com.akashic.modern.world.level.block.state.BlockState;

public class LeverMovingInteraction extends SimpleBlockMovingInteraction {

	@Override
	protected BlockState handle(EntityPlayer player, Contraption contraption, BlockPos pos, BlockState currentState) {
		playSound(player, SoundEvents.LEVER_CLICK, currentState.getValue(LeverBlock.POWERED) ? 0.5f : 0.6f);
		return currentState.cycle(LeverBlock.POWERED);
	}

}
