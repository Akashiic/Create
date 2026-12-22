package com.simibubi.create.content.trains.entity;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.SectionPos;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import com.akashic.modern.neoforge.event.entity.EntityEvent;

/**
 * Removes all Carriage entities in chunks that aren't ticking
 */
public class CarriageEntityHandler {

	public static void onEntityEnterSection(EntityEvent.EnteringSection event) {
		if (!event.didChunkChange())
			return;
		Entity entity = event.getEntity();
		if (!(entity instanceof CarriageContraptionEntity cce))
			return;
		SectionPos newPos = event.getNewPos();
		World level = entity.level();
		if (level.isRemote)
			return;
		if (!isActiveChunk(level, newPos.center()))
			cce.leftTickingChunks = true;
	}

	public static void validateCarriageEntity(CarriageContraptionEntity entity) {
		if (!entity.isAlive())
			return;
		World level = entity.level();
		if (level.isRemote)
			return;
		if (!isActiveChunk(level, entity.blockPosition()))
			entity.leftTickingChunks = true;
	}

	public static boolean isActiveChunk(World level, BlockPos pos) {
		if (level instanceof WorldServer serverLevel)
			return serverLevel.isPositionEntityTicking(pos);
		return false;
	}

}
