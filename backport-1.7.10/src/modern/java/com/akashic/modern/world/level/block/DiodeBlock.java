package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import com.akashic.modern.world.ticks.TickPriority;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** Base do repetidor e do comparador: um lado de entrada, um de saída, com atraso. */
public abstract class DiodeBlock extends HorizontalDirectionalBlock implements com.akashic.modern.world.level.block.kind.DiodeBlock {

    protected static final VoxelShape SHAPE = Shapes.box16(0, 0, 0, 16, 2, 16);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    protected DiodeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, World level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below)
            .isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void tick(BlockState state, WorldServer level, BlockPos pos, Random random) {
        if (isLocked(level, pos, state)) return;
        boolean powered = state.getValue(POWERED);
        boolean shouldTurnOn = shouldTurnOn(level, pos, state);
        if (powered && !shouldTurnOn) {
            level.setBlock(pos, state.setValue(POWERED, false), 2);
        } else if (!powered) {
            level.setBlock(pos, state.setValue(POWERED, true), 2);
            // Pulso curto demais: acende assim mesmo e se apaga depois do atraso.
            if (!shouldTurnOn) level.scheduleTick(pos, this, getDelay(state), TickPriority.VERY_HIGH);
        }
    }

    @Override
    public int getDirectSignal(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return state.getSignal(level, pos, side);
    }

    @Override
    public int getSignal(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return state.getValue(POWERED) && state.getValue(FACING) == side ? getOutputSignal(level, pos, state) : 0;
    }

    @Override
    public void neighborChanged(BlockState state, World level, BlockPos pos, Block block, BlockPos fromPos,
        boolean isMoving) {
        if (state.canSurvive(level, pos)) {
            checkTickOnNeighbor(level, pos, state);
            return;
        }
        level.destroyBlock(pos, true);
        for (Direction direction : Direction.values()) level.updateNeighborsAt(pos.relative(direction), this);
    }

    protected void checkTickOnNeighbor(World level, BlockPos pos, BlockState state) {
        if (isLocked(level, pos, state)) return;
        boolean powered = state.getValue(POWERED);
        if (powered == shouldTurnOn(level, pos, state) || level.getBlockTicks()
            .willTickThisTick(pos, this)) return;
        TickPriority priority = shouldPrioritize(level, pos, state) ? TickPriority.EXTREMELY_HIGH
            : powered ? TickPriority.VERY_HIGH : TickPriority.HIGH;
        level.scheduleTick(pos, this, getDelay(state), priority);
    }

    public boolean isLocked(World level, BlockPos pos, BlockState state) {
        return false;
    }

    protected boolean shouldTurnOn(World level, BlockPos pos, BlockState state) {
        return getInputSignal(level, pos, state) > 0;
    }

    protected int getInputSignal(World level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        BlockPos input = pos.relative(facing);
        int signal = level.getSignal(input, facing);
        if (signal >= 15) return signal;
        BlockState wire = level.getBlockState(input);
        return Math.max(signal, wire.is(Blocks.REDSTONE_WIRE) ? wire.getMeta() : 0);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(
            FACING,
            context.getHorizontalDirection()
                .getOpposite());
    }

    @Override
    public void setPlacedBy(World level, BlockPos pos, BlockState state, EntityLivingBase placer, ItemStack stack) {
        if (shouldTurnOn(level, pos, state)) level.scheduleTick(pos, this, 1);
    }

    @Override
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState oldState, boolean isMoving) {
        updateNeighborsInFront(level, pos, state);
    }

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (isMoving || state.is(newState.getBlock())) return;
        super.onRemove(state, level, pos, newState, false);
        updateNeighborsInFront(level, pos, state);
    }

    protected void updateNeighborsInFront(World level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        BlockPos output = pos.relative(facing.getOpposite());
        level.neighborChanged(output, this, pos);
        level.updateNeighborsAtExceptFromFacing(output, this, facing);
    }

    protected int getOutputSignal(IBlockAccess level, BlockPos pos, BlockState state) {
        return 15;
    }

    public static boolean isDiode(BlockState state) {
        return state.getBlock() instanceof DiodeBlock || state.getBlock() instanceof BlockRedstoneDiode;
    }

    /** A saída entra de lado em outro diodo, que então tem de ver a mudança antes. */
    public boolean shouldPrioritize(IBlockAccess level, BlockPos pos, BlockState state) {
        Direction output = state.getValue(FACING)
            .getOpposite();
        BlockState next = level.getBlockState(pos.relative(output));
        if (next.getBlock() instanceof DiodeBlock) return next.getValue(FACING) != output;
        return next.getBlock() instanceof BlockRedstoneDiode
            && Direction.from2DDataValue(next.getMeta() & 3) != output;
    }

    protected abstract int getDelay(BlockState state);
}
