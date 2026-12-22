package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;

/** Coluna de bolhas. O 1.7.10 não tem; vale para a do Et Futurum. */
public interface BubbleColumnBlock {

    BooleanProperty DRAG_DOWN = BlockStateProperties.DRAG;
}
