package com.akashic.modern.world.level.block;

import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.shapes.BooleanOp;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/** Fogueira, que o 1.7.10 não tem. Queima quem pisa, apaga na água e solta fumaça alta sobre um fardo de feno. */
public class CampfireBlock extends ModernBlock implements SimpleWaterloggedBlock {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty SIGNAL_FIRE = BlockStateProperties.SIGNAL_FIRE;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape SHAPE = Shapes.box16(0, 0, 0, 16, 7, 16);
    /** A fumaça passa por blocos estreitos como a cerca; só para nos que tapam este miolo. */
    private static final VoxelShape SMOKE_COLUMN = Shapes.box16(6, 0, 6, 10, 16, 10);
    private static final int SMOKE_REACH = 5;

    private final boolean sparks;
    private final int fireDamage;

    /** @param sparks se solta faíscas de lava, como a comum e ao contrário da de almas */
    public CampfireBlock(boolean sparks, int fireDamage, Properties properties) {
        super(properties);
        this.sparks = sparks;
        this.fireDamage = fireDamage;
        registerDefaultState(
            defaultBlockState().setValue(LIT, true)
                .setValue(SIGNAL_FIRE, false)
                .setValue(WATERLOGGED, false)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(LIT, SIGNAL_FIRE, WATERLOGGED, FACING);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        World level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean water = level.getFluidState(pos)
            .getType() == Fluids.WATER;
        return defaultBlockState().setValue(WATERLOGGED, water)
            .setValue(LIT, !water)
            .setValue(SIGNAL_FIRE, isSmokeSource(level.getBlockState(pos.below())))
            .setValue(FACING, context.getHorizontalDirection());
    }

    private static boolean isSmokeSource(BlockState below) {
        return below.is(net.minecraft.init.Blocks.hay_block);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        if (direction == Direction.DOWN) return state.setValue(SIGNAL_FIRE, isSmokeSource(neighborState));
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void entityInside(BlockState state, World level, BlockPos pos, Entity entity) {
        if (state.getValue(LIT) && entity instanceof EntityLivingBase)
            entity.attackEntityFrom(DamageSource.inFire, fireDamage);
        super.entityInside(state, level, pos, entity);
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        if (!state.getValue(LIT)) return;
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        if (random.nextInt(10) == 0) level.playLocalSound(
            x,
            y,
            z,
            SoundEvents.CAMPFIRE_CRACKLE,
            SoundSource.BLOCKS,
            0.5F + random.nextFloat(),
            random.nextFloat() * 0.7F + 0.6F,
            false);
        if (sparks && random.nextInt(5) == 0)
            level.spawnParticle("lava", x, y, z, random.nextFloat() / 2, 5.0E-5, random.nextFloat() / 2);
    }

    @Override
    public boolean placeLiquid(World level, BlockPos pos, BlockState state, FluidState fluid) {
        if (state.getValue(WATERLOGGED) || fluid.getType() != Fluids.WATER) return false;
        if (state.getValue(LIT)) {
            if (!level.isRemote)
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1, 1);
            dowse(null, level, pos, state);
        }
        level.setBlock(
            pos,
            state.setValue(WATERLOGGED, true)
                .setValue(LIT, false),
            3);
        level.scheduleTick(pos, fluid.getType(), Fluids.WATER.getTickDelay(level));
        return true;
    }

    /** Fumaça de quando o fogo apaga. Quem chama é que troca o estado do bloco. */
    public static void dowse(Entity source, World level, BlockPos pos, BlockState state) {
        if (!level.isRemote) return;
        Random random = level.rand;
        for (int i = 0; i < 20; i++) level.spawnParticle(
            "smoke",
            pos.getX() + 0.25 + random.nextDouble() / 2 * (random.nextBoolean() ? 1 : -1),
            pos.getY() + 0.4,
            pos.getZ() + 0.25 + random.nextDouble() / 2 * (random.nextBoolean() ? 1 : -1),
            0,
            0.005,
            0);
    }

    /** Diz se há uma fogueira acesa até cinco blocos abaixo, sem nada no caminho que segure a fumaça. */
    public static boolean isSmokeyPos(World level, BlockPos pos) {
        for (int i = 1; i <= SMOKE_REACH; i++) {
            BlockPos below = pos.below(i);
            BlockState state = level.getBlockState(below);
            if (isLitCampfire(state)) return true;
            VoxelShape obstacle = state.getCollisionShape(level, below, CollisionContext.empty());
            if (Shapes.joinIsNotEmpty(SMOKE_COLUMN, obstacle, BooleanOp.AND)) return isLitCampfire(level.getBlockState(below.below()));
        }
        return false;
    }

    public static boolean isLitCampfire(BlockState state) {
        return state.hasProperty(LIT) && state.is(BlockTags.CAMPFIRES) && state.getValue(LIT);
    }

    public static boolean canLight(BlockState state) {
        return state.is(BlockTags.CAMPFIRES) && state.hasProperty(WATERLOGGED)
            && state.hasProperty(LIT)
            && !state.getValue(WATERLOGGED)
            && !state.getValue(LIT);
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
