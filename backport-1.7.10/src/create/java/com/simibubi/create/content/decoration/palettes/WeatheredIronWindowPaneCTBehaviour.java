package com.simibubi.create.content.decoration.palettes;

import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTType;
import com.simibubi.create.foundation.block.connected.GlassPaneCTBehaviour;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import java.util.Random;
import net.minecraft.world.IBlockAccess;
import com.akashic.modern.world.level.block.state.BlockState;

public class WeatheredIronWindowPaneCTBehaviour extends GlassPaneCTBehaviour {

	private List<CTSpriteShiftEntry> shifts;

	public WeatheredIronWindowPaneCTBehaviour() {
		super(null);
		this.shifts = List.of(AllSpriteShifts.OLD_FACTORY_WINDOW_1, AllSpriteShifts.OLD_FACTORY_WINDOW_2,
			AllSpriteShifts.OLD_FACTORY_WINDOW_3, AllSpriteShifts.OLD_FACTORY_WINDOW_4);
	}

	@Override
	public @Nullable CTSpriteShiftEntry getShift(BlockState state, Random rand, Direction direction,
		TextureAtlasSprite sprite) {
		if (direction.getAxis() == Axis.Y || sprite == null)
			return null;
		CTSpriteShiftEntry entry = shifts.get(rand.nextInt(shifts.size()));
		if (entry.getOriginal() == sprite)
			return entry;
		return super.getShift(state, rand, direction, sprite);
	}

	@Override
	public @Nullable CTSpriteShiftEntry getShift(BlockState state, Direction direction,
		@Nullable TextureAtlasSprite sprite) {
		return null;
	}

	@Override
	public @Nullable CTType getDataType(IBlockAccess world, BlockPos pos, BlockState state, Direction direction) {
		return AllCTTypes.RECTANGLE;
	}

}
