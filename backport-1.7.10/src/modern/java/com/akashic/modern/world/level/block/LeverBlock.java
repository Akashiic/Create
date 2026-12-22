package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.AttachFace;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;

/** Alavanca. */
public interface LeverBlock {

    DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    BooleanProperty POWERED = BlockStateProperties.POWERED;
    EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;
}
