package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;

/** Ovo de tartaruga. Nem o 1.7.10 nem o Et Futurum têm; é o nome que o Create procura. */
public interface TurtleEggBlock {

    IntegerProperty EGGS = BlockStateProperties.EGGS;
}
