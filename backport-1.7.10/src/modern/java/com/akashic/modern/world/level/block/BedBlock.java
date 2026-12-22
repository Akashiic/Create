package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BedPart;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;

/** Cama. */
public interface BedBlock {

    DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
    BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;
}
