package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockSetType;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.block.state.properties.DoorHingeSide;
import com.akashic.modern.world.level.block.state.properties.DoubleBlockHalf;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Porta de dois blocos. */
public class DoorBlock extends ModernBlock implements com.akashic.modern.world.level.block.kind.DoorBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final EnumProperty<DoorHingeSide> HINGE = BlockStateProperties.DOOR_HINGE;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    protected static final VoxelShape SOUTH_AABB = Shapes.box16(0, 0, 0, 16, 16, 3);
    protected static final VoxelShape NORTH_AABB = Shapes.box16(0, 0, 13, 16, 16, 16);
    protected static final VoxelShape WEST_AABB = Shapes.box16(13, 0, 0, 16, 16, 16);
    protected static final VoxelShape EAST_AABB = Shapes.box16(0, 0, 0, 3, 16, 16);

    private final BlockSetType type;

    public DoorBlock(BlockSetType type, Properties properties) {
        super(properties.sound(type.soundType()));
        this.type = type;
        registerDefaultState(
            defaultBlockState().setValue(FACING, Direction.NORTH)
                .setValue(OPEN, false)
                .setValue(HINGE, DoorHingeSide.LEFT)
                .setValue(POWERED, false)
                .setValue(HALF, DoubleBlockHalf.LOWER));
    }

    public BlockSetType type() {
        return type;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(HALF, FACING, OPEN, HINGE, POWERED);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        Direction side = state.getValue(FACING);
        if (state.getValue(OPEN)) side = state.getValue(HINGE) == DoorHingeSide.RIGHT ? side.getCounterClockWise()
            : side.getClockWise();
        return switch (side) {
            case SOUTH -> SOUTH_AABB;
            case WEST -> WEST_AABB;
            case NORTH -> NORTH_AABB;
            default -> EAST_AABB;
        };
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        DoubleBlockHalf half = state.getValue(HALF);
        if (direction.getAxis() == Direction.Axis.Y && half == DoubleBlockHalf.LOWER == (direction == Direction.UP)) {
            return neighborState.getBlock() instanceof DoorBlock && neighborState.getValue(HALF) != half
                ? neighborState.setValue(HALF, half)
                : Blocks.AIR.defaultBlockState();
        }
        if (half == DoubleBlockHalf.LOWER && direction == Direction.DOWN && !state.canSurvive(level, pos))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockState playerWillDestroy(World level, BlockPos pos, BlockState state, EntityPlayer player) {
        if (!level.isRemote && (player.isCreative() || !player.canHarvestBlock(this)))
            DoublePlantBlock.preventDropFromBottomPart(level, pos, state, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return type != PathComputationType.WATER && state.getValue(OPEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        World level = context.getLevel();
        if (pos.getY() >= level.getMaxBuildHeight() - 1 || !level.getBlockState(pos.above())
            .canBeReplaced(context)) return null;
        boolean powered = level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above());
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection())
            .setValue(HINGE, getHinge(context))
            .setValue(POWERED, powered)
            .setValue(OPEN, powered)
            .setValue(HALF, DoubleBlockHalf.LOWER);
    }

    @Override
    public void setPlacedBy(World level, BlockPos pos, BlockState state, EntityLivingBase placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), 3);
    }

    /** A dobradiça fica do lado da parede, longe de outra porta e, sem nada em volta, do lado do clique. */
    private DoorHingeSide getHinge(BlockPlaceContext context) {
        World level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getHorizontalDirection();
        BlockPos left = pos.relative(facing.getCounterClockWise());
        BlockPos right = pos.relative(facing.getClockWise());
        int balance = 0;
        if (isFull(level, left)) balance--;
        if (isFull(level, left.above())) balance--;
        if (isFull(level, right)) balance++;
        if (isFull(level, right.above())) balance++;
        boolean doorLeft = isLowerDoor(level.getBlockState(left));
        boolean doorRight = isLowerDoor(level.getBlockState(right));
        if ((!doorLeft || doorRight) && balance <= 0) {
            if ((!doorRight || doorLeft) && balance >= 0) {
                int x = facing.getStepX();
                int z = facing.getStepZ();
                Vec3 click = context.getClickLocation();
                double dx = click.x - pos.getX();
                double dz = click.z - pos.getZ();
                boolean toRight = x < 0 && dz < 0.5 || x > 0 && dz > 0.5 || z < 0 && dx > 0.5 || z > 0 && dx < 0.5;
                return toRight ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT;
            }
            return DoorHingeSide.LEFT;
        }
        return DoorHingeSide.RIGHT;
    }

    private static boolean isFull(World level, BlockPos pos) {
        return level.getBlockState(pos)
            .isCollisionShapeFullBlock(level, pos);
    }

    private static boolean isLowerDoor(BlockState state) {
        if (state.getBlock() instanceof DoorBlock) return state.getValue(HALF) == DoubleBlockHalf.LOWER;
        return state.getBlock() instanceof BlockDoor && (state.getMeta() & 8) == 0;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, World level, BlockPos pos, EntityPlayer player,
        BlockHitResult hit) {
        if (!type.canOpenByHand()) return InteractionResult.PASS;
        BlockState toggled = state.cycle(OPEN);
        level.setBlock(pos, toggled, 10);
        playSound(player, level, pos, toggled.getValue(OPEN));
        return InteractionResult.sidedSuccess(level.isRemote);
    }

    public boolean isOpen(BlockState state) {
        return state.getValue(OPEN);
    }

    public void setOpen(Entity entity, World level, BlockState state, BlockPos pos, boolean open) {
        if (!state.is(this) || state.getValue(OPEN) == open) return;
        level.setBlock(pos, state.setValue(OPEN, open), 10);
        playSound(entity, level, pos, open);
    }

    @Override
    public void neighborChanged(BlockState state, World level, BlockPos pos, Block block, BlockPos fromPos,
        boolean isMoving) {
        BlockPos other = pos.relative(state.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN);
        boolean powered = level.hasNeighborSignal(pos) || level.hasNeighborSignal(other);
        if (defaultBlockState().is(block) || powered == state.getValue(POWERED)) return;
        if (powered != state.getValue(OPEN)) playSound(null, level, pos, powered);
        level.setBlock(
            pos,
            state.setValue(POWERED, powered)
                .setValue(OPEN, powered),
            2);
    }

    @Override
    public boolean canSurvive(BlockState state, World level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState support = level.getBlockState(below);
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? support.isFaceSturdy(level, below, Direction.UP)
            : support.is(this);
    }

    private void playSound(Entity source, World level, BlockPos pos, boolean open) {
        level.playSound(
            source instanceof EntityPlayer player ? player : null,
            pos,
            open ? type.doorOpen() : type.doorClose(),
            SoundSource.BLOCKS,
            1,
            level.rand.nextFloat() * 0.1F + 0.9F);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return mirror == Mirror.NONE ? state
            : state.rotate(mirror.getRotation(state.getValue(FACING)))
                .cycle(HINGE);
    }

    @Override
    public long getSeed(BlockState state, BlockPos pos) {
        return Mth.getSeed(pos.getX(), state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.getY() : pos.getY() - 1, pos.getZ());
    }

    public static boolean isWoodenDoor(World level, BlockPos pos) {
        return isWoodenDoor(level.getBlockState(pos));
    }

    public static boolean isWoodenDoor(BlockState state) {
        if (state.getBlock() instanceof DoorBlock door) return door.type()
            .canOpenByHand();
        return state.getBlock() instanceof BlockDoor && state.getMaterial() == Material.wood;
    }
}
