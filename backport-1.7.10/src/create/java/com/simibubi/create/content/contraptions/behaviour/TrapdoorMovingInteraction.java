package com.simibubi.create.content.contraptions.behaviour;

import com.simibubi.create.content.contraptions.Contraption;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.level.block.TrapDoorBlock;
import com.akashic.modern.world.level.block.state.BlockState;

public class TrapdoorMovingInteraction extends SimpleBlockMovingInteraction {

	@Override
	protected BlockState handle(EntityPlayer player, Contraption contraption, BlockPos pos, BlockState currentState) {
		SoundEvent sound = currentState.getValue(TrapDoorBlock.OPEN) ? SoundEvents.WOODEN_TRAPDOOR_CLOSE
			: SoundEvents.WOODEN_TRAPDOOR_OPEN;
		float pitch = player.level().random.nextFloat() * 0.1F + 0.9F;
		playSound(player, sound, pitch);
		return currentState.cycle(TrapDoorBlock.OPEN);
	}

	@Override
	protected boolean updateColliders() {
		return true;
	}

}
