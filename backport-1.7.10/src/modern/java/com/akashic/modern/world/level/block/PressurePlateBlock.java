package com.akashic.modern.world.level.block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;

/** Placa de pressão que só liga e desliga, ao contrário das de peso. */
public interface PressurePlateBlock extends BasePressurePlateBlock {

    BooleanProperty POWERED = BlockStateProperties.POWERED;
}
