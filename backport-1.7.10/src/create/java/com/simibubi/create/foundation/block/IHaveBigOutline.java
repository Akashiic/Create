package com.simibubi.create.foundation.block;

import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlock;
import com.simibubi.create.content.trains.track.TrackBlock;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.IBlockAccess;
import com.akashic.modern.world.level.block.state.BlockBehaviour;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.ModernBlock;

/**
 * Implementing this interface will allow you to have bigger outlines when overriding {@link ModernBlock#getInteractionShape(BlockState, IBlockAccess, BlockPos)}
 * <p>
 * For examples look at {@link TrackBlock} and {@link SlidingDoorBlock}
 */
public interface IHaveBigOutline { }
