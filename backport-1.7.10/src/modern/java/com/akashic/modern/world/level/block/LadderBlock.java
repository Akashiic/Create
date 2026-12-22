package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Escada de mão presa à parede. */
public class LadderBlock extends ModernBlock implements com.akashic.modern.world.level.block.kind.LadderBlock, SimpleWaterloggedBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected static final VoxelShape EAST_AABB = Shapes.box16(0, 0, 0, 3, 16, 16);
    protected static final VoxelShape WEST_AABB = Shapes.box16(13, 0, 0, 16, 16, 16);
    protected static final VoxelShape SOUTH_AABB = Shapes.box16(0, 0, 0, 16, 16, 3);
    protected static final VoxelShape NORTH_AABB = Shapes.box16(0, 0, 13, 16, 16, 16);

    public LadderBlock(Properties properties) {
        super(properties);
        registerDefaultState(
            defaultBlockState().setValue(FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH_AABB;
            case WEST -> WEST_AABB;
            case EAST -> EAST_AABB;
            default -> NORTH_AABB;
        };
    }

    @Override
    public boolean canSurvive(BlockState state, World level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos support = pos.relative(facing.getOpposite());
        return level.getBlockState(support)
            .isFaceSturdy(level, support, facing);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        if (direction.getOpposite() == state.getValue(FACING) && !state.canSurvive(level, pos))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        World level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!context.replacingClickedOnBlock()) {
            // Clicar na frente de uma escada não põe outra colada de costas para ela.
            BlockState clicked = level.getBlockState(
                pos.relative(
                    context.getClickedFace()
                        .getOpposite()));
            if (clicked.is(this) && clicked.getValue(FACING) == context.getClickedFace()) return null;
        }
        FluidState fluid = level.getFluidState(pos);
        for (Direction direction : context.getNearestLookingDirections()) if (direction.getAxis()
            .isHorizontal()) {
                BlockState state = defaultBlockState().setValue(FACING, direction.getOpposite());
                if (state.canSurvive(level, pos))
                    return state.setValue(WATERLOGGED, fluid.isSource() && fluid.is(Fluids.WATER));
            }
        return null;
    }

    @Override
    public boolean isLadder(IBlockAccess level, int x, int y, int z, EntityLivingBase entity) {
        return true;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
