package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;

/** Tocha de redstone. */
public interface RedstoneTorchBlock extends BaseTorchBlock {

    BooleanProperty LIT = BlockStateProperties.LIT;
}
