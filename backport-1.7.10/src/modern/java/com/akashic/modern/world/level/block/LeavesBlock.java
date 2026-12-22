package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;

/** Folhas. As do 1.7.10 não guardam a distância até o tronco, só se foram postas à mão. */
public interface LeavesBlock {

    IntegerProperty DISTANCE = BlockStateProperties.DISTANCE;
    BooleanProperty PERSISTENT = BlockStateProperties.PERSISTENT;
}
