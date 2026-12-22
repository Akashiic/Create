package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;

/** Placa de parede. No 1.7.10 a de chão é da mesma classe, e não tem {@link #FACING}. */
public interface WallSignBlock extends SignBlock {

    DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
}
