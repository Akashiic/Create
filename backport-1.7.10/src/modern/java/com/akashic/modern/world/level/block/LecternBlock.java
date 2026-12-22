package com.akashic.modern.world.level.block;

import java.util.Random;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/**
 * Forma, giro e sinal do atril, para blocos que têm o corpo dele. O atril de livros do mundo é o do Et Futurum; este não
 * guarda livro, e a entidade de bloco fica por conta de quem herda.
 */
public class LecternBlock extends ModernBlock implements EntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty HAS_BOOK = BlockStateProperties.HAS_BOOK;

    private static final double THIRD = 13 / 3D;
    private static final VoxelShape STAND = Shapes.or(Shapes.box16(0, 0, 0, 16, 2, 16), Shapes.box16(4, 2, 4, 12, 14, 12));
    private static final VoxelShape COLLISION = Shapes.or(STAND, Shapes.box16(0, 15, 0, 16, 15, 16));
    // O tampo inclinado vira três degraus, mais baixos do lado de quem lê.
    private static final VoxelShape NORTH_SHAPE = Shapes.or(
        STAND,
        Shapes.box16(0, 10, 1, 16, 14, 1 + THIRD),
        Shapes.box16(0, 12, 1 + THIRD, 16, 16, 1 + 2 * THIRD),
        Shapes.box16(0, 14, 1 + 2 * THIRD, 16, 18, 14));
    private static final VoxelShape SOUTH_SHAPE = Shapes.or(
        STAND,
        Shapes.box16(0, 10, 15 - THIRD, 16, 14, 15),
        Shapes.box16(0, 12, 15 - 2 * THIRD, 16, 16, 15 - THIRD),
        Shapes.box16(0, 14, 2, 16, 18, 15 - 2 * THIRD));
    private static final VoxelShape WEST_SHAPE = Shapes.or(
        STAND,
        Shapes.box16(1, 10, 0, 1 + THIRD, 14, 16),
        Shapes.box16(1 + THIRD, 12, 0, 1 + 2 * THIRD, 16, 16),
        Shapes.box16(1 + 2 * THIRD, 14, 0, 14, 18, 16));
    private static final VoxelShape EAST_SHAPE = Shapes.or(
        STAND,
        Shapes.box16(15 - THIRD, 10, 0, 15, 14, 16),
        Shapes.box16(15 - 2 * THIRD, 12, 0, 15 - THIRD, 16, 16),
        Shapes.box16(2, 14, 0, 15 - 2 * THIRD, 18, 16));

    public LecternBlock(Properties properties) {
        super(properties);
        registerDefaultState(
            defaultBlockState().setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false)
                .setValue(HAS_BOOK, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(FACING, POWERED, HAS_BOOK);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH_SHAPE;
            case WEST -> WEST_SHAPE;
            case EAST -> EAST_SHAPE;
            default -> NORTH_SHAPE;
        };
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return COLLISION;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, IBlockAccess level, BlockPos pos) {
        return STAND;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(
            FACING,
            context.getHorizontalDirection()
                .getOpposite());
    }

    @Override
    public TileEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.is(newState.getBlock())) return;
        super.onRemove(state, level, pos, newState, isMoving);
        // O sinal forte alimenta o bloco de baixo, que precisa saber que ele acabou.
        if (state.getValue(POWERED)) level.updateNeighborsAt(pos.below(), this);
    }

    @Override
    public void tick(BlockState state, WorldServer level, BlockPos pos, Random random) {
        level.setBlock(pos, state.setValue(POWERED, false), 3);
        level.updateNeighborsAt(pos.below(), this);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return side == Direction.UP ? getSignal(state, level, pos, side) : 0;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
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
