package com.akashic.modern.world.level.block;

import net.minecraft.init.Blocks;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import com.akashic.modern.world.level.block.state.properties.RailShape;

/** Trilho elétrico. O ativador é da mesma classe. */
public interface PoweredRailBlock {

    EnumProperty<RailShape> SHAPE = BlockStateProperties.RAIL_SHAPE_STRAIGHT;
    BooleanProperty POWERED = BlockStateProperties.POWERED;

    default boolean isActivatorRail() {
        return this == (Object) Blocks.activator_rail;
    }
}
