package com.simibubi.create.foundation.block.connected;

import javax.annotation.Nullable;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;

public class HorizontalCTBehaviour extends ConnectedTextureBehaviour.Base {

	protected CTSpriteShiftEntry topShift;
	protected CTSpriteShiftEntry layerShift;

	public HorizontalCTBehaviour(CTSpriteShiftEntry layerShift) {
		this(layerShift, null);
	}

	public HorizontalCTBehaviour(CTSpriteShiftEntry layerShift, CTSpriteShiftEntry topShift) {
		this.layerShift = layerShift;
		this.topShift = topShift;
	}

	@Override
	public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
		return direction.getAxis()
			.isHorizontal() ? layerShift : topShift;
	}

}