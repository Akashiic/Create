package com.akashic.modern.world.level.block;

import java.util.Random;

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
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/**
 * Para-raios, que o 1.7.10 não tem. Puxa para si os raios que cairiam por perto e solta um pulso de redstone quando é
 * atingido. Só vale quando não há nada acima dele.
 */
public class LightningRodBlock extends ModernBlock implements SimpleWaterloggedBlock {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    /** Alcance, em blocos, medido na horizontal. */
    public static final int RANGE = 128;
    private static final int PULSE = 8;

    private static final VoxelShape UPRIGHT = Shapes.box16(6, 0, 6, 10, 16, 10);
    private static final VoxelShape NORTH_SOUTH = Shapes.box16(6, 6, 0, 10, 10, 16);
    private static final VoxelShape EAST_WEST = Shapes.box16(0, 6, 6, 16, 10, 10);

    public LightningRodBlock(Properties properties) {
        super(properties);
        registerDefaultState(
            defaultBlockState().setValue(FACING, Direction.UP)
                .setValue(POWERED, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(FACING, POWERED, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)
            .getAxis()) {
            case Y -> UPRIGHT;
            case Z -> NORTH_SOUTH;
            case X -> EAST_WEST;
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean water = context.getLevel()
            .getFluidState(context.getClickedPos())
            .getType() == Fluids.WATER;
        return defaultBlockState().setValue(FACING, context.getClickedFace())
            .setValue(WATERLOGGED, water);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    /**
     * O para-raios mais perto de onde um raio ia cair, ou {@code null}. Só procura no que está carregado.
     *
     * @param x coluna do raio
     * @param z coluna do raio
     */
    public static BlockPos findNear(World level, int x, int z) {
        BlockPos best = null;
        long nearest = (long) RANGE * RANGE + 1;
        for (int dx = -RANGE; dx <= RANGE; dx++) for (int dz = -RANGE; dz <= RANGE; dz++) {
            long distance = (long) dx * dx + (long) dz * dz;
            if (distance >= nearest || !level.blockExists(x + dx, 0, z + dz)) continue;
            int top = level.getPrecipitationHeight(x + dx, z + dz) - 1;
            if (!(level.getBlock(x + dx, top, z + dz) instanceof LightningRodBlock)) continue;
            nearest = distance;
            best = new BlockPos(x + dx, top, z + dz);
        }
        return best;
    }

    public void onLightningStrike(BlockState state, World level, BlockPos pos) {
        level.setBlock(pos, state.setValue(POWERED, true), 3);
        updateBehind(state, level, pos);
        level.scheduleTick(pos, this, PULSE);
    }

    /** O sinal forte alimenta o bloco em que ele está preso. */
    private void updateBehind(BlockState state, World level, BlockPos pos) {
        level.updateNeighborsAt(
            pos.relative(
                state.getValue(FACING)
                    .getOpposite()),
            this);
    }

    @Override
    public void tick(BlockState state, WorldServer level, BlockPos pos, Random random) {
        level.setBlock(pos, state.setValue(POWERED, false), 3);
        updateBehind(state, level, pos);
    }

    @Override
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState oldState, boolean isMoving) {
        // Uma estrutura copiada no meio do pulso ficaria ligada para sempre.
        if (!state.is(oldState.getBlock()) && state.getValue(POWERED)) level.scheduleTick(pos, this, PULSE);
    }

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.is(newState.getBlock())) return;
        if (state.getValue(POWERED)) updateBehind(state, level, pos);
        super.onRemove(state, level, pos, newState, isMoving);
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
        return state.getValue(FACING) == side ? getSignal(state, level, pos, side) : 0;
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
