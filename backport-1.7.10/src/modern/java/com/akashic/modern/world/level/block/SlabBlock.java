package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import com.akashic.modern.world.level.block.state.properties.SlabType;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import net.minecraft.world.IBlockAccess;

/** Laje: metade de baixo, de cima ou bloco inteiro. */
public class SlabBlock extends ModernBlock implements com.akashic.modern.world.level.block.kind.SlabBlock, SimpleWaterloggedBlock {

    public static final EnumProperty<SlabType> TYPE = BlockStateProperties.SLAB_TYPE;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected static final VoxelShape BOTTOM_AABB = Shapes.box16(0, 0, 0, 16, 8, 16);
    protected static final VoxelShape TOP_AABB = Shapes.box16(0, 8, 0, 16, 16, 16);

    public SlabBlock(Properties properties) {
        super(properties);
        registerDefaultState(
            defaultBlockState().setValue(TYPE, SlabType.BOTTOM)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(TYPE, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(TYPE)) {
            case DOUBLE -> Shapes.block();
            case TOP -> TOP_AABB;
            case BOTTOM -> BOTTOM_AABB;
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        BlockState existing = context.getLevel()
            .getBlockState(pos);
        if (existing.is(this)) return existing.setValue(TYPE, SlabType.DOUBLE)
            .setValue(WATERLOGGED, false);
        Direction face = context.getClickedFace();
        boolean top = face == Direction.DOWN
            || face != Direction.UP && context.getClickLocation().y - pos.getY() > 0.5;
        return defaultBlockState().setValue(TYPE, top ? SlabType.TOP : SlabType.BOTTOM)
            .setValue(WATERLOGGED, existing.getFluidState().isSource() && existing.getFluidState().is(Fluids.WATER));
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        SlabType type = state.getValue(TYPE);
        if (type == SlabType.DOUBLE || !context.getItemInHand()
            .is(asItem())) return false;
        if (!context.replacingClickedOnBlock()) return true;
        boolean upperHalf = context.getClickLocation().y - context.getClickedPos()
            .getY() > 0.5;
        Direction face = context.getClickedFace();
        if (type == SlabType.BOTTOM) return face == Direction.UP || upperHalf && face.getAxis()
            .isHorizontal();
        return face == Direction.DOWN || !upperHalf && face.getAxis()
            .isHorizontal();
    }

    @Override
    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return type == PathComputationType.WATER && state.isWaterlogged();
    }
}
