package com.akashic.modern.world.level.block;

import java.util.Random;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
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
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/**
 * Andaime, que o 1.7.10 não tem. Sustenta quem está em cima, deixa passar quem está dentro e só alcança seis blocos
 * para o lado a partir de um apoio; além disso, cai.
 */
public class ScaffoldingBlock extends ModernBlock implements SimpleWaterloggedBlock {

    public static final int STABILITY_MAX_DISTANCE = 7;

    /** De 0 a 7. A das folhas tem o mesmo nome, mas começa em 1. */
    public static final IntegerProperty DISTANCE = IntegerProperty.create("distance", 0, STABILITY_MAX_DISTANCE);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty BOTTOM = BlockStateProperties.BOTTOM;

    private static final VoxelShape STANDING = Shapes.or(
        Shapes.box16(0, 14, 0, 16, 16, 16),
        Shapes.box16(0, 0, 0, 2, 16, 2),
        Shapes.box16(14, 0, 0, 16, 16, 2),
        Shapes.box16(0, 0, 14, 2, 16, 16),
        Shapes.box16(14, 0, 14, 16, 16, 16));
    private static final VoxelShape FLOOR = Shapes.box16(0, 0, 0, 16, 2, 16);
    /** O que não toca o chão ganha uma travessa embaixo. */
    private static final VoxelShape OVERHANG = Shapes.or(
        STANDING,
        Shapes.box16(0, 0, 0, 2, 2, 16),
        Shapes.box16(14, 0, 0, 16, 2, 16),
        Shapes.box16(0, 0, 14, 16, 2, 16),
        Shapes.box16(0, 0, 0, 16, 2, 2));
    private static final VoxelShape BLOCK_BELOW = Shapes.box16(0, -16, 0, 16, 0, 16);

    public ScaffoldingBlock(Properties properties) {
        super(properties);
        registerDefaultState(
            defaultBlockState().setValue(DISTANCE, STABILITY_MAX_DISTANCE)
                .setValue(WATERLOGGED, false)
                .setValue(BOTTOM, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(DISTANCE, WATERLOGGED, BOTTOM);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        // Com o andaime na mão, o bloco inteiro pode ser clicado, para dar para emendar outro.
        if (context.isHoldingItem(asItem())) return Shapes.block();
        return state.getValue(BOTTOM) ? OVERHANG : STANDING;
    }

    @Override
    public VoxelShape getInteractionShape(BlockState state, IBlockAccess level, BlockPos pos) {
        return Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        if (context.isAbove(Shapes.block(), pos, true) && !context.isDescending()) return STANDING;
        return state.getValue(DISTANCE) != 0 && state.getValue(BOTTOM) && context.isAbove(BLOCK_BELOW, pos, true)
            ? FLOOR
            : Shapes.empty();
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return context.getItemInHand()
            .is(asItem());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        World level = context.getLevel();
        int distance = getDistance(level, pos);
        return defaultBlockState().setValue(
            WATERLOGGED,
            level.getFluidState(pos)
                .getType() == Fluids.WATER)
            .setValue(DISTANCE, distance)
            .setValue(BOTTOM, isBottom(level, pos, distance));
    }

    @Override
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isRemote) level.scheduleTick(pos, this, 1);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        if (!level.isRemote) level.scheduleTick(pos, this, 1);
        return state;
    }

    @Override
    public void tick(BlockState state, WorldServer level, BlockPos pos, Random random) {
        int distance = getDistance(level, pos);
        BlockState updated = state.setValue(DISTANCE, distance)
            .setValue(BOTTOM, isBottom(level, pos, distance));
        if (distance < STABILITY_MAX_DISTANCE) {
            if (!updated.equals(state)) level.setBlock(pos, updated, 3);
        } else if (state.getValue(DISTANCE) < STABILITY_MAX_DISTANCE) level.destroyBlock(pos, true);
        // Posto já sem apoio, cai inteiro em vez de quebrar.
        else fall(level, pos, updated);
    }

    private static void fall(WorldServer level, BlockPos pos, BlockState state) {
        BlockState dry = state.setValue(WATERLOGGED, false);
        EntityFallingBlock entity = new EntityFallingBlock(
            level,
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            dry.getBlock(),
            dry.getMeta());
        // No tique 1 a entidade do 1.7.10 troca o bloco por ar. Pulando esse tique, a água que estava nele fica.
        entity.field_145812_b = 1;
        level.setBlock(
            pos,
            state.getFluidState()
                .createLegacyBlock(),
            3);
        level.spawnEntityInWorld(entity);
    }

    @Override
    public boolean canSurvive(BlockState state, World level, BlockPos pos) {
        return getDistance(level, pos) < STABILITY_MAX_DISTANCE;
    }

    private boolean isBottom(IBlockAccess level, BlockPos pos, int distance) {
        return distance > 0 && !level.getBlockState(pos.below())
            .is(this);
    }

    /** Quantos andaimes separam {@code pos} do apoio mais próximo; {@value #STABILITY_MAX_DISTANCE} é sem apoio. */
    public static int getDistance(IBlockAccess level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState support = level.getBlockState(below);
        int distance = STABILITY_MAX_DISTANCE;
        if (isPlainScaffolding(support)) distance = support.getValue(DISTANCE);
        else if (support.isFaceSturdy(level, below, Direction.UP)) return 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState next = level.getBlockState(pos.relative(side));
            if (isPlainScaffolding(next)) distance = Math.min(distance, next.getValue(DISTANCE) + 1);
        }
        return distance;
    }

    /** Os andaimes de metal do Create não contam: eles não caem nem sustentam os de bambu para o lado. */
    private static boolean isPlainScaffolding(BlockState state) {
        return state.getBlock()
            .getClass() == ScaffoldingBlock.class;
    }

    @Override
    public boolean isLadder(IBlockAccess level, int x, int y, int z, EntityLivingBase entity) {
        return true;
    }

    /** Diz se {@code entity} sobe e desce por aqui como num andaime: pular sobe e agachar desce. */
    public boolean isScaffolding(BlockState state, World level, BlockPos pos, EntityLivingBase entity) {
        return true;
    }
}
