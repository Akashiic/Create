package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.akashic.modern.world.level.block.state.properties.RailShape;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Trilho. Os carrinhos do 1.7.10 só reconhecem os próprios trilhos; quem os faz andar sobre estes são os mixins de carrinho. */
public abstract class BaseRailBlock extends ModernBlock
    implements com.akashic.modern.world.level.block.kind.BaseRailBlock, SimpleWaterloggedBlock {

    protected static final VoxelShape FLAT_AABB = Shapes.box16(0, 0, 0, 16, 2, 16);
    protected static final VoxelShape HALF_BLOCK_AABB = Shapes.box16(0, 0, 0, 16, 8, 16);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private final boolean isStraight;

    protected BaseRailBlock(boolean isStraight, Properties properties) {
        super(properties);
        this.isStraight = isStraight;
    }

    public static boolean isRail(World level, BlockPos pos) {
        return isRail(level.getBlockState(pos));
    }

    public static boolean isRail(BlockState state) {
        return state.getBlock() instanceof BaseRailBlock || state.getBlock() instanceof BlockRailBase;
    }

    public boolean isStraight() {
        return isStraight;
    }

    public abstract Property<RailShape> getShapeProperty();

    /** Direção que o carrinho em {@code cart} encontra neste trilho. */
    public RailShape getRailDirection(BlockState state, IBlockAccess level, BlockPos pos, EntityMinecart cart) {
        return state.getValue(getShapeProperty());
    }

    public float getRailMaxSpeed(BlockState state, World level, BlockPos pos, EntityMinecart cart) {
        return 0.4F;
    }

    public void onMinecartPass(BlockState state, World level, BlockPos pos, EntityMinecart cart) {}

    public boolean isFlexibleRail(BlockState state, IBlockAccess level, BlockPos pos) {
        return !isStraight;
    }

    public boolean canMakeSlopes(BlockState state, IBlockAccess level, BlockPos pos) {
        return true;
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return state.is(this) && state.getValue(getShapeProperty())
            .isAscending() ? HALF_BLOCK_AABB : FLAT_AABB;
    }

    @Override
    public boolean canSurvive(BlockState state, World level, BlockPos pos) {
        return canSupport(level, pos.below());
    }

    private static boolean canSupport(World level, BlockPos pos) {
        return level.getBlockState(pos)
            .isFaceSturdy(level, pos, Direction.UP);
    }

    @Override
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!oldState.is(state.getBlock())) updateState(state, level, pos, isMoving);
    }

    protected BlockState updateState(BlockState state, World level, BlockPos pos, boolean isMoving) {
        state = updateDir(level, pos, state, true);
        if (isStraight) level.neighborChanged(state, pos, this, pos, isMoving);
        return state;
    }

    @Override
    public void neighborChanged(BlockState state, World level, BlockPos pos, Block block, BlockPos fromPos,
        boolean isMoving) {
        if (level.isRemote || !level.getBlockState(pos)
            .is(this)) return;
        RailShape shape = state.getValue(getShapeProperty());
        if (!shouldBeRemoved(pos, level, shape)) {
            updateState(state, level, pos, block);
            return;
        }
        dropResources(state, level, pos, null, null, ItemStacks.EMPTY);
        level.removeBlock(pos, isMoving);
    }

    private static boolean shouldBeRemoved(BlockPos pos, World level, RailShape shape) {
        if (!canSupport(level, pos.below())) return true;
        Direction uphill = switch (shape) {
            case ASCENDING_EAST -> Direction.EAST;
            case ASCENDING_WEST -> Direction.WEST;
            case ASCENDING_NORTH -> Direction.NORTH;
            case ASCENDING_SOUTH -> Direction.SOUTH;
            default -> null;
        };
        return uphill != null && !canSupport(level, pos.relative(uphill));
    }

    protected void updateState(BlockState state, World level, BlockPos pos, Block neighbor) {}

    protected BlockState updateDir(World level, BlockPos pos, BlockState state, boolean alwaysPlace) {
        if (level.isRemote) return state;
        return new RailState(level, pos, state).place(level.hasNeighborSignal(pos), alwaysPlace, state.getValue(getShapeProperty()))
            .getState();
    }

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (isMoving) return;
        super.onRemove(state, level, pos, newState, false);
        if (state.getValue(getShapeProperty())
            .isAscending()) level.updateNeighborsAt(pos.above(), this);
        if (isStraight) {
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.below(), this);
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel()
            .getFluidState(context.getClickedPos());
        boolean eastWest = context.getHorizontalDirection()
            .getAxis() == Direction.Axis.X;
        return defaultBlockState().setValue(getShapeProperty(), eastWest ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH)
            .setValue(WATERLOGGED, fluid.isSource() && fluid.is(Fluids.WATER));
    }
}
