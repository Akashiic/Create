package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockWall;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Grade e painel de vidro. */
public class IronBarsBlock extends CrossCollisionBlock implements com.akashic.modern.world.level.block.kind.IronBarsBlock {

    public IronBarsBlock(Properties properties) {
        super(1, 1, 16, 16, 16, properties);
        registerDefaultState(
            defaultBlockState().setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(NORTH, EAST, WEST, SOUTH, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        World level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        FluidState fluid = level.getFluidState(pos);
        BlockState state = defaultBlockState();
        for (Direction side : Direction.Plane.HORIZONTAL)
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side), attachesAt(level, pos, side));
        return state.setValue(WATERLOGGED, fluid.isSource() && fluid.is(Fluids.WATER));
    }

    private boolean attachesAt(IBlockAccess level, BlockPos pos, Direction side) {
        BlockPos other = pos.relative(side);
        BlockState neighbor = level.getBlockState(other);
        return attachsTo(neighbor, neighbor.isFaceSturdy(level, other, side.getOpposite()));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        if (direction.getAxis()
            .isVertical()) return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        return state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), attachesAt(level, pos, direction));
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        if (adjacentState.is(this)) {
            if (direction.getAxis()
                .isVertical()) return true;
            if (state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction))
                && adjacentState.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction.getOpposite()))) return true;
        }
        return super.skipRendering(state, adjacentState, direction);
    }

    public final boolean attachsTo(BlockState state, boolean solidSide) {
        return !isExceptionForConnection(state) && solidSide || state.getBlock() instanceof IronBarsBlock
            || state.getBlock() instanceof BlockPane || state.getBlock() instanceof WallBlock
            || state.getBlock() instanceof BlockWall
            || state.is(BlockTags.WALLS);
    }
}
