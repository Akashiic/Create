package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;

/** Tocha de parede. No 1.7.10 é o mesmo bloco da tocha de chão, que não tem {@link #FACING}. */
public interface WallTorchBlock extends BaseTorchBlock {

    DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
}
