package com.akashic.modern.world.level.block;

import java.util.Random;

import net.minecraft.block.Block;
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
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/** Coral em forma de planta, que o 1.7.10 não tem. O vivo morre pouco depois de ficar sem água por perto. */
public class CoralPlantBlock extends ModernBlock implements SimpleWaterloggedBlock {

    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape SHAPE = Shapes.box16(2, 0, 2, 14, 15, 14);

    private final Block dead;

    /** @param dead o que ele vira sem água, ou {@code null} se este já é o morto */
    public CoralPlantBlock(Block dead, Properties properties) {
        super(properties);
        this.dead = dead;
        registerDefaultState(defaultBlockState().setValue(WATERLOGGED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel()
            .getFluidState(context.getClickedPos());
        return defaultBlockState().setValue(WATERLOGGED, fluid.getType() == Fluids.WATER && fluid.isSource());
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
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
        dieIfDry(state, level, pos);
        if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState oldState, boolean isMoving) {
        dieIfDry(state, level, pos);
    }

    private void dieIfDry(BlockState state, World level, BlockPos pos) {
        if (dead != null && !isWet(state, level, pos)) level.scheduleTick(pos, this, 60 + level.rand.nextInt(40));
    }

    private static boolean isWet(BlockState state, World level, BlockPos pos) {
        if (state.getValue(WATERLOGGED)) return true;
        for (Direction side : Direction.values()) if (level.getFluidState(pos.relative(side))
            .getType() == Fluids.WATER) return true;
        return false;
    }

    @Override
    public void tick(BlockState state, WorldServer level, BlockPos pos, Random random) {
        if (dead != null && !isWet(state, level, pos)) level.setBlock(
            pos,
            dead.defaultBlockState()
                .setValue(WATERLOGGED, false),
            2);
    }
}
