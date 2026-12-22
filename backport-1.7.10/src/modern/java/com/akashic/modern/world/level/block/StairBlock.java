package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import com.akashic.modern.world.level.block.state.properties.Half;
import com.akashic.modern.world.level.block.state.properties.StairsShape;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Escada, com os cantos formados pelas vizinhas. */
public class StairBlock extends ModernBlock implements com.akashic.modern.world.level.block.kind.StairBlock, SimpleWaterloggedBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final EnumProperty<StairsShape> SHAPE = BlockStateProperties.STAIRS_SHAPE;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    // Quais dos quatro cantos do lado oposto à laje estão cheios: bit 0 noroeste, 1 nordeste, 2 sudoeste, 3 sudeste.
    private static final VoxelShape[] BOTTOM_SHAPES = shapes(false);
    private static final VoxelShape[] TOP_SHAPES = shapes(true);

    protected final BlockState baseState;

    public StairBlock(BlockState baseState, Properties properties) {
        super(properties);
        this.baseState = baseState;
        registerDefaultState(
            defaultBlockState().setValue(FACING, Direction.NORTH)
                .setValue(HALF, Half.BOTTOM)
                .setValue(SHAPE, StairsShape.STRAIGHT)
                .setValue(WATERLOGGED, false));
    }

    private static VoxelShape[] shapes(boolean top) {
        VoxelShape[] shapes = new VoxelShape[16];
        for (int corners = 0; corners < 16; corners++) {
            VoxelShape shape = top ? SlabBlock.TOP_AABB : SlabBlock.BOTTOM_AABB;
            for (int i = 0; i < 4; i++) if ((corners & 1 << i) != 0) {
                int x = (i & 1) * 8;
                int z = (i >> 1) * 8;
                int y = top ? 0 : 8;
                shape = Shapes.or(shape, Shapes.box16(x, y, z, x + 8, y + 8, z + 8));
            }
            shapes[corners] = shape;
        }
        return shapes;
    }

    private static int half(Direction side) {
        return switch (side) {
            case NORTH -> 0b0011;
            case SOUTH -> 0b1100;
            case WEST -> 0b0101;
            case EAST -> 0b1010;
            default -> 0;
        };
    }

    private static int corners(BlockState state) {
        Direction facing = state.getValue(FACING);
        int back = half(facing);
        int left = half(facing.getCounterClockWise());
        int right = half(facing.getClockWise());
        return switch (state.getValue(SHAPE)) {
            case STRAIGHT -> back;
            case OUTER_LEFT -> back & left;
            case OUTER_RIGHT -> back & right;
            case INNER_LEFT -> back | left;
            case INNER_RIGHT -> back | right;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(FACING, HALF, SHAPE, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return (state.getValue(HALF) == Half.TOP ? TOP_SHAPES : BOTTOM_SHAPES)[corners(state)];
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        FluidState fluid = context.getLevel()
            .getFluidState(pos);
        boolean top = face == Direction.DOWN
            || face != Direction.UP && context.getClickLocation().y - pos.getY() > 0.5;
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection())
            .setValue(HALF, top ? Half.TOP : Half.BOTTOM)
            .setValue(WATERLOGGED, fluid.isSource() && fluid.is(Fluids.WATER));
        return state.setValue(SHAPE, getStairsShape(state, context.getLevel(), pos));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        return direction.getAxis()
            .isHorizontal() ? state.setValue(SHAPE, getStairsShape(state, level, pos))
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    private static StairsShape getStairsShape(BlockState state, IBlockAccess level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockState back = level.getBlockState(pos.relative(facing));
        if (isStairs(back) && state.getValue(HALF) == back.getValue(HALF)) {
            Direction other = back.getValue(FACING);
            if (other.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, other.getOpposite()))
                return other == facing.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
        }
        BlockState front = level.getBlockState(pos.relative(facing.getOpposite()));
        if (isStairs(front) && state.getValue(HALF) == front.getValue(HALF)) {
            Direction other = front.getValue(FACING);
            if (other.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, other))
                return other == facing.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
        }
        return StairsShape.STRAIGHT;
    }

    private static boolean canTakeShape(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        BlockState neighbor = level.getBlockState(pos.relative(side));
        return !isStairs(neighbor) || neighbor.getValue(FACING) != state.getValue(FACING)
            || neighbor.getValue(HALF) != state.getValue(HALF);
    }

    public static boolean isStairs(BlockState state) {
        return state.getBlock() instanceof StairBlock;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        Direction facing = state.getValue(FACING);
        boolean flips = mirror == Mirror.LEFT_RIGHT && facing.getAxis() == Direction.Axis.Z
            || mirror == Mirror.FRONT_BACK && facing.getAxis() == Direction.Axis.X;
        if (!flips) return super.mirror(state, mirror);
        BlockState turned = state.rotate(Rotation.CLOCKWISE_180);
        return switch (state.getValue(SHAPE)) {
            case OUTER_LEFT -> turned.setValue(SHAPE, StairsShape.OUTER_RIGHT);
            case OUTER_RIGHT -> turned.setValue(SHAPE, StairsShape.OUTER_LEFT);
            // No jogo original os cantos internos só trocam de lado no espelho esquerda-direita.
            case INNER_LEFT -> turned
                .setValue(SHAPE, mirror == Mirror.LEFT_RIGHT ? StairsShape.INNER_RIGHT : StairsShape.INNER_LEFT);
            case INNER_RIGHT -> turned
                .setValue(SHAPE, mirror == Mirror.LEFT_RIGHT ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT);
            case STRAIGHT -> turned;
        };
    }

    @Override
    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
