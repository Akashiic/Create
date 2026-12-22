package com.simibubi.create.content.equipment.symmetryWand.mirror;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.common.collect.ImmutableList;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.util.StringRepresentable;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class EmptyMirror extends SymmetryMirror {

	public static enum Align implements StringRepresentable {
		None("none");

		private final String name;
		private Align(String name) { this.name = name; }
		@Override public String getSerializedName() { return name; }
		@Override public String toString() { return name; }
	}

	public EmptyMirror(Vec3 pos) {
		super(pos);
		orientation = Align.None;
	}

	@Override
	protected void setOrientation() {
	}

	@Override
	public void setOrientation(int index) {
		this.orientation = Align.values()[index];
		orientationIndex = index;
	}

	@Override
	public Map<BlockPos, BlockState> process(BlockPos position, BlockState block) {
		return new HashMap<>();
	}

	@Override
	public String typeName() {
		return EMPTY;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public PartialModel getModel() {
		return null;
	}

	@Override
	public List<Component> getAlignToolTips() {
		return ImmutableList.of();
	}

}
