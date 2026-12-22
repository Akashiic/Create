package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;

/** Tocha de redstone na parede. No chão, que no 1.7.10 é o mesmo bloco, não tem {@link #FACING}. */
public interface RedstoneWallTorchBlock extends RedstoneTorchBlock {

    DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
}
