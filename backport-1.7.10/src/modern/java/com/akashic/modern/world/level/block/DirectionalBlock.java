package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;

/** Bloco virado para uma das seis direções. A subclasse declara e define {@code FACING}. */
public abstract class DirectionalBlock extends ModernBlock {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    protected DirectionalBlock(Properties properties) {
        super(properties);
    }
}
