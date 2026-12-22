package com.simibubi.create.api.schematic.requirement;

import com.simibubi.create.content.schematics.requirement.ItemRequirement;

import com.akashic.modern.world.level.block.state.BlockState;

public interface SpecialBlockEntityItemRequirement {
	ItemRequirement getRequiredItems(BlockState state);
}
