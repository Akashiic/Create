package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import com.akashic.modern.world.level.block.state.properties.WallSide;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.shapes.BooleanOp;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockWall;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Muro, com braços baixos ou altos e um poste quando preciso. */
public class WallBlock extends ModernBlock implements com.akashic.modern.world.level.block.kind.WallBlock, SimpleWaterloggedBlock {

    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final EnumProperty<WallSide> EAST_WALL = BlockStateProperties.EAST_WALL;
    public static final EnumProperty<WallSide> NORTH_WALL = BlockStateProperties.NORTH_WALL;
    public static final EnumProperty<WallSide> SOUTH_WALL = BlockStateProperties.SOUTH_WALL;
    public static final EnumProperty<WallSide> WEST_WALL = BlockStateProperties.WEST_WALL;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final Direction[] SIDES = { Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST };
    private static final VoxelShape POST_TEST = Shapes.box16(7, 0, 7, 9, 16, 9);
    private static final VoxelShape[] SIDE_TESTS = { Shapes.box16(7, 0, 0, 9, 16, 9), Shapes.box16(7, 0, 7, 16, 16, 9),
        Shapes.box16(7, 0, 7, 9, 16, 16), Shapes.box16(0, 0, 7, 9, 16, 9) };

    private final Map<Integer, VoxelShape> shapes = new ConcurrentHashMap<>();
    private final Map<Integer, VoxelShape> collisionShapes = new ConcurrentHashMap<>();

    public WallBlock(Properties properties) {
        super(properties);
        BlockState state = defaultBlockState().setValue(UP, true)
            .setValue(WATERLOGGED, false);
        for (Direction side : SIDES) state = state.setValue(property(side), WallSide.NONE);
        registerDefaultState(state);
    }

    private static EnumProperty<WallSide> property(Direction side) {
        return switch (side) {
            case NORTH -> NORTH_WALL;
            case EAST -> EAST_WALL;
            case SOUTH -> SOUTH_WALL;
            default -> WEST_WALL;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(UP, NORTH_WALL, EAST_WALL, WEST_WALL, SOUTH_WALL, WATERLOGGED);
    }

    private static VoxelShape makeShape(BlockState state, float low, float tall) {
        VoxelShape shape = state.getValue(UP) ? Shapes.box16(4, 0, 4, 12, tall, 12) : Shapes.empty();
        for (Direction side : SIDES) {
            WallSide height = state.getValue(property(side));
            if (height == WallSide.NONE) continue;
            float top = height == WallSide.TALL ? tall : low;
            shape = Shapes.or(
                shape,
                Shapes.box16(
                    side == Direction.WEST ? 0 : 5,
                    0,
                    side == Direction.NORTH ? 0 : 5,
                    side == Direction.EAST ? 16 : 11,
                    top,
                    side == Direction.SOUTH ? 16 : 11));
        }
        return shape;
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return shapes.computeIfAbsent(state.getMeta(), m -> makeShape(state, 14, 16));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return collisionShapes.computeIfAbsent(state.getMeta(), m -> makeShape(state, 24, 24));
    }

    @Override
    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    private boolean connectsTo(IBlockAccess level, BlockPos pos, Direction side) {
        BlockPos other = pos.relative(side);
        BlockState state = level.getBlockState(other);
        if (state.getBlock() instanceof WallBlock || state.getBlock() instanceof BlockWall
            || state.is(BlockTags.WALLS)
            || state.getBlock() instanceof IronBarsBlock
            || state.getBlock() instanceof BlockPane) return true;
        // Os portões de 1.7.10 guardam em 2 bits para onde olham; ligam-se pelos lados do batente.
        if (state.getBlock() instanceof BlockFenceGate) return Direction.from2DDataValue(state.getMeta() & 3)
            .getAxis() != side.getAxis();
        return !isExceptionForConnection(state) && state.isFaceSturdy(level, other, side.getOpposite());
    }

    private BlockState connect(IBlockAccess level, BlockPos pos, BlockState state) {
        for (Direction side : SIDES)
            state = state.setValue(property(side), connectsTo(level, pos, side) ? WallSide.LOW : WallSide.NONE);
        return shape(level, pos, state);
    }

    private BlockState shape(IBlockAccess level, BlockPos pos, BlockState state) {
        BlockPos abovePos = pos.above();
        BlockState above = level.getBlockState(abovePos);
        VoxelShape covering = above.getCollisionShape(level, abovePos)
            .getFaceShape(Direction.DOWN);
        for (int i = 0; i < 4; i++) {
            EnumProperty<WallSide> side = property(SIDES[i]);
            if (state.getValue(side) != WallSide.NONE)
                state = state.setValue(side, covers(covering, SIDE_TESTS[i]) ? WallSide.TALL : WallSide.LOW);
        }
        return state.setValue(UP, shouldRaisePost(state, above, covering));
    }

    private static boolean covers(VoxelShape shape, VoxelShape test) {
        return !Shapes.joinIsNotEmpty(test, shape, BooleanOp.ONLY_FIRST);
    }

    private static boolean shouldRaisePost(BlockState state, BlockState above, VoxelShape covering) {
        if (above.getBlock() instanceof WallBlock && above.getValue(UP)) return true;
        WallSide north = state.getValue(NORTH_WALL);
        WallSide south = state.getValue(SOUTH_WALL);
        WallSide east = state.getValue(EAST_WALL);
        WallSide west = state.getValue(WEST_WALL);
        boolean noNorth = north == WallSide.NONE;
        boolean noSouth = south == WallSide.NONE;
        boolean noEast = east == WallSide.NONE;
        boolean noWest = west == WallSide.NONE;
        if (noNorth && noSouth && noWest && noEast || noNorth != noSouth || noWest != noEast) return true;
        if (north == WallSide.TALL && south == WallSide.TALL || east == WallSide.TALL && west == WallSide.TALL)
            return false;
        return above.is(BlockTags.WALL_POST_OVERRIDE) || covers(covering, POST_TEST);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        FluidState fluid = context.getLevel()
            .getFluidState(pos);
        return connect(
            context.getLevel(),
            pos,
            defaultBlockState().setValue(WATERLOGGED, fluid.isSource() && fluid.is(Fluids.WATER)));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN)
            return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        if (direction == Direction.UP) return shape(level, pos, state);
        boolean connected = connectsTo(level, pos, direction);
        return shape(level, pos, state.setValue(property(direction), connected ? WallSide.LOW : WallSide.NONE));
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, IBlockAccess level, BlockPos pos) {
        return !state.isWaterlogged();
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        BlockState result = state;
        for (Direction side : SIDES)
            result = result.setValue(property(rotation.rotate(side)), state.getValue(property(side)));
        return result;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> state.setValue(NORTH_WALL, state.getValue(SOUTH_WALL))
                .setValue(SOUTH_WALL, state.getValue(NORTH_WALL));
            case FRONT_BACK -> state.setValue(EAST_WALL, state.getValue(WEST_WALL))
                .setValue(WEST_WALL, state.getValue(EAST_WALL));
            default -> super.mirror(state, mirror);
        };
    }
}
