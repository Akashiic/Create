package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;

/** Cacau. */
public interface CocoaBlock {

    int MAX_AGE = 2;
    DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    IntegerProperty AGE = BlockStateProperties.AGE_2;
}
