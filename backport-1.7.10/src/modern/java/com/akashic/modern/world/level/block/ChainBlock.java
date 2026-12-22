package com.akashic.modern.world.level.block;

import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;

/** Corrente. O 1.7.10 não tem; vale para a do Et Futurum. */
public interface ChainBlock {

    EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
}
