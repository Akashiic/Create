package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.BlockState;

/** Gelo que derrete. */
public interface IceBlock {

    static BlockState meltsInto() {
        return Blocks.WATER.defaultBlockState();
    }
}
