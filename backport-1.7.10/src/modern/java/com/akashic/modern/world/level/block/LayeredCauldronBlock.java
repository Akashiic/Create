package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;

/** Caldeirão com água. No 1.7.10 o vazio é o mesmo bloco, e nele {@link #LEVEL} não existe. */
public interface LayeredCauldronBlock {

    int MIN_FILL_LEVEL = 1;
    int MAX_FILL_LEVEL = 3;
    IntegerProperty LEVEL = BlockStateProperties.LEVEL_CAULDRON;

    default boolean isFull(BlockState state) {
        return state.hasProperty(LEVEL) && state.getValue(LEVEL) == MAX_FILL_LEVEL;
    }
}
