package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;

/** Observador. O 1.7.10 não tem; vale para o do Et Futurum. */
public interface ObserverBlock {

    DirectionProperty FACING = BlockStateProperties.FACING;
    BooleanProperty POWERED = BlockStateProperties.POWERED;
}
