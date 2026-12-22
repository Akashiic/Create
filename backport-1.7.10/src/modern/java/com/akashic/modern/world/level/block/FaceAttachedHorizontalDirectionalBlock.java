package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.AttachFace;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.World;

/** Bloco preso ao chão, à parede ou ao teto, como a alavanca e o botão. */
public abstract class FaceAttachedHorizontalDirectionalBlock extends HorizontalDirectionalBlock implements com.akashic.modern.world.level.block.kind.FaceAttachedHorizontalDirectionalBlock {

    public static final EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;

    protected FaceAttachedHorizontalDirectionalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canSurvive(BlockState state, World level, BlockPos pos) {
        return canAttach(level, pos, getConnectedDirection(state).getOpposite());
    }

    public static boolean canAttach(World level, BlockPos pos, Direction toSupport) {
        BlockPos support = pos.relative(toSupport);
        return level.getBlockState(support)
            .isFaceSturdy(level, support, toSupport.getOpposite());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        for (Direction direction : context.getNearestLookingDirections()) {
            boolean vertical = direction.getAxis()
                .isVertical();
            AttachFace face = !vertical ? AttachFace.WALL
                : direction == Direction.UP ? AttachFace.CEILING : AttachFace.FLOOR;
            BlockState state = defaultBlockState().setValue(FACE, face)
                .setValue(FACING, vertical ? context.getHorizontalDirection() : direction.getOpposite());
            if (state.canSurvive(context.getLevel(), context.getClickedPos())) return state;
        }
        return null;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        if (getConnectedDirection(state).getOpposite() == direction && !state.canSurvive(level, pos))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    /** Lado para onde o bloco aponta, oposto ao apoio. */
    protected static Direction getConnectedDirection(BlockState state) {
        return switch (state.getValue(FACE)) {
            case CEILING -> Direction.DOWN;
            case FLOOR -> Direction.UP;
            case WALL -> state.getValue(FACING);
        };
    }
}
