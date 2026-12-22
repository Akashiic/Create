package com.simibubi.create.content.logistics.tunnel;

import javax.annotation.Nullable;

import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTType;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.world.IBlockAccess;
import com.akashic.modern.world.level.block.state.BlockState;

public class BrassTunnelCTBehaviour extends ConnectedTextureBehaviour.Base {

	@Override
	public @Nullable CTType getDataType(IBlockAccess world, BlockPos pos, BlockState state, Direction direction) {
		if (!(world.getBlockEntity(pos) instanceof BrassTunnelBlockEntity tunnelBE)
			|| !tunnelBE.hasDistributionBehaviour())
			return null;
		return super.getDataType(world, pos, state, direction);
	}

	@Override
	public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
		return direction == Direction.UP ? AllSpriteShifts.BRASS_TUNNEL_TOP : null;
	}

	@Override
	protected boolean reverseUVs(BlockState state, Direction face) {
		return true;
	}

	@Override
	public boolean connectsTo(BlockState state, BlockState other, IBlockAccess reader, BlockPos pos,
		BlockPos otherPos, Direction face) {
		int yDiff = otherPos.getY() - pos.getY();
		int zDiff = otherPos.getZ() - pos.getZ();
		if (yDiff != 0)
			return false;

		if (!(reader.getBlockEntity(pos) instanceof BrassTunnelBlockEntity tunnelBE))
			return false;
		boolean leftSide = zDiff > 0;
		return tunnelBE.isConnected(leftSide);
	}

}
