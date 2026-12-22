package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;

/** Portão de cerca. */
public interface FenceGateBlock {

    DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    BooleanProperty OPEN = BlockStateProperties.OPEN;
    BooleanProperty POWERED = BlockStateProperties.POWERED;
}
