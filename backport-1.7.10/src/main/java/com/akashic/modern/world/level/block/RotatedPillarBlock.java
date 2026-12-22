package com.akashic.modern.world.level.block;

import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;

/** Bloco deitado no eixo da face em que foi colocado. */
public class RotatedPillarBlock extends ModernBlock {

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;

    public RotatedPillarBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Y));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(AXIS);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return rotatePillar(state, rotation);
    }

    public static BlockState rotatePillar(BlockState state, Rotation rotation) {
        if (rotation != Rotation.CLOCKWISE_90 && rotation != Rotation.COUNTERCLOCKWISE_90) return state;
        return switch (state.getValue(AXIS)) {
            case X -> state.setValue(AXIS, Direction.Axis.Z);
            case Z -> state.setValue(AXIS, Direction.Axis.X);
            case Y -> state;
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(
            AXIS,
            context.getClickedFace()
                .getAxis());
    }
}
