package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;

/** Funil. */
public interface HopperBlock {

    DirectionProperty FACING = BlockStateProperties.FACING_HOPPER;
    BooleanProperty ENABLED = BlockStateProperties.ENABLED;
}
