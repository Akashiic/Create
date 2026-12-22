package com.simibubi.create.content.contraptions.behaviour;

import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public abstract class SimpleBlockMovingInteraction extends MovingInteractionBehaviour {

	@Override
	public boolean handlePlayerInteraction(EntityPlayer player, InteractionHand activeHand, BlockPos localPos,
		AbstractContraptionEntity contraptionEntity) {
		Contraption contraption = contraptionEntity.getContraption();
		StructureBlockInfo info = contraption.getBlocks()
			.get(localPos);

		BlockState newState = handle(player, contraption, localPos, info.state());
		if (info.state() == newState)
			return false;

		setContraptionBlockData(contraptionEntity, localPos, new StructureBlockInfo(info.pos(), newState, info.nbt()));
		if (updateColliders())
			contraption.invalidateColliders();
		return true;
	}

	protected boolean updateColliders() {
		return false;
	}

	protected void playSound(EntityPlayer player, SoundEvent sound, float pitch) {
		player.level().playSound(player, player.blockPosition(), sound, SoundSource.BLOCKS, 0.3f, pitch);
	}

	protected abstract BlockState handle(EntityPlayer player, Contraption contraption, BlockPos pos,
		BlockState currentState);

}
