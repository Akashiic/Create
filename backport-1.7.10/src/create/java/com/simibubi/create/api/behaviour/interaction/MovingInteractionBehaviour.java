package com.simibubi.create.api.behaviour.interaction;

import org.apache.commons.lang3.tuple.MutablePair;

import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.tterrag.registrate.util.nullness.NonNullConsumer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * MovingInteractionBehaviors define behavior of blocks on contraptions
 * when interacted with by players or collided with by entities.
 */
public abstract class MovingInteractionBehaviour {
	public static final SimpleRegistry<Block, MovingInteractionBehaviour> REGISTRY = SimpleRegistry.create();

	/**
	 * Creates a consumer that will register a behavior to a block. Useful for Registrate.
	 */
	public static <B extends Block> NonNullConsumer<? super B> interactionBehaviour(MovingInteractionBehaviour behaviour) {
		return b -> REGISTRY.register(b, behaviour);
	}

	protected void setContraptionActorData(AbstractContraptionEntity contraptionEntity, int index,
										   StructureBlockInfo info, MovementContext ctx) {
		contraptionEntity.getContraption().getActors().remove(index);
		contraptionEntity.getContraption().getActors().add(index, MutablePair.of(info, ctx));
		if (contraptionEntity.level().isRemote)
			contraptionEntity.getContraption()
				.invalidateClientContraptionChildren();
	}

	protected void setContraptionBlockData(AbstractContraptionEntity contraptionEntity, BlockPos pos,
		StructureBlockInfo info) {
		if (contraptionEntity.level().isRemote)
			return;
		contraptionEntity.setBlock(pos, info);
	}

	public boolean handlePlayerInteraction(EntityPlayer player, InteractionHand activeHand, BlockPos localPos,
		AbstractContraptionEntity contraptionEntity) {
		return true;
	}

	public void handleEntityCollision(Entity entity, BlockPos localPos, AbstractContraptionEntity contraptionEntity) {}

}
