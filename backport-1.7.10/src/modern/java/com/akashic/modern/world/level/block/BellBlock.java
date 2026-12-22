package com.akashic.modern.world.level.block;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.entity.projectile.Projectile;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.entity.BellBlockEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityTicker;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BellAttachType;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/**
 * Sino, que o 1.7.10 não tem. Fica no chão, no teto, numa parede ou entre duas, e toca com um clique no lado certo ou
 * com redstone. O balanço é da entidade de bloco, que precisa ser um {@link Ringable}.
 */
public class BellBlock extends ModernBlock implements EntityBlock {

    /** Entidade de bloco que balança quando o sino toca. */
    public interface Ringable {

        void onHit(Direction direction);
    }

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<BellAttachType> ATTACHMENT = BlockStateProperties.BELL_ATTACHMENT;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    /** Acima desta altura o clique pega o suporte, e não o sino. */
    private static final double HIGHEST_HIT = 0.8124;

    private static final VoxelShape CUP = Shapes.or(Shapes.box16(5, 6, 5, 11, 13, 11), Shapes.box16(4, 4, 4, 12, 6, 12));
    private static final VoxelShape FLOOR_NORTH_SOUTH = Shapes.box16(0, 0, 4, 16, 16, 12);
    private static final VoxelShape FLOOR_EAST_WEST = Shapes.box16(4, 0, 0, 12, 16, 16);
    private static final VoxelShape HANGING = Shapes.or(CUP, Shapes.box16(7, 13, 7, 9, 16, 9));
    private static final VoxelShape BETWEEN_NORTH_SOUTH = Shapes.or(CUP, Shapes.box16(7, 13, 0, 9, 15, 16));
    private static final VoxelShape BETWEEN_EAST_WEST = Shapes.or(CUP, Shapes.box16(0, 13, 7, 16, 15, 9));
    private static final VoxelShape TO_NORTH = Shapes.or(CUP, Shapes.box16(7, 13, 0, 9, 15, 13));
    private static final VoxelShape TO_SOUTH = Shapes.or(CUP, Shapes.box16(7, 13, 3, 9, 15, 16));
    private static final VoxelShape TO_WEST = Shapes.or(CUP, Shapes.box16(0, 13, 7, 13, 15, 9));
    private static final VoxelShape TO_EAST = Shapes.or(CUP, Shapes.box16(3, 13, 7, 16, 15, 9));

    public BellBlock(Properties properties) {
        super(properties);
        registerDefaultState(
            defaultBlockState().setValue(FACING, Direction.NORTH)
                .setValue(ATTACHMENT, BellAttachType.FLOOR)
                .setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(FACING, ATTACHMENT, POWERED);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        boolean northSouth = facing.getAxis() == Direction.Axis.Z;
        return switch (state.getValue(ATTACHMENT)) {
            case FLOOR -> northSouth ? FLOOR_NORTH_SOUTH : FLOOR_EAST_WEST;
            case CEILING -> HANGING;
            case DOUBLE_WALL -> northSouth ? BETWEEN_NORTH_SOUTH : BETWEEN_EAST_WEST;
            case SINGLE_WALL -> switch (facing) {
                case NORTH -> TO_NORTH;
                case SOUTH -> TO_SOUTH;
                case EAST -> TO_EAST;
                default -> TO_WEST;
            };
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        World level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        Direction.Axis axis = face.getAxis();
        if (axis == Direction.Axis.Y) {
            BlockState state = defaultBlockState()
                .setValue(ATTACHMENT, face == Direction.DOWN ? BellAttachType.CEILING : BellAttachType.FLOOR)
                .setValue(FACING, context.getHorizontalDirection());
            return state.canSurvive(level, pos) ? state : null;
        }
        boolean between = FaceAttachedHorizontalDirectionalBlock.canAttach(level, pos, face)
            && FaceAttachedHorizontalDirectionalBlock.canAttach(level, pos, face.getOpposite());
        BlockState state = defaultBlockState().setValue(FACING, face.getOpposite())
            .setValue(ATTACHMENT, between ? BellAttachType.DOUBLE_WALL : BellAttachType.SINGLE_WALL);
        if (state.canSurvive(level, pos)) return state;
        boolean floor = FaceAttachedHorizontalDirectionalBlock.canAttach(level, pos, Direction.DOWN);
        state = state.setValue(ATTACHMENT, floor ? BellAttachType.FLOOR : BellAttachType.CEILING);
        return state.canSurvive(level, pos) ? state : null;
    }

    /** Lado em que está o apoio. */
    private static Direction supportSide(BlockState state) {
        return switch (state.getValue(ATTACHMENT)) {
            case FLOOR -> Direction.DOWN;
            case CEILING -> Direction.UP;
            default -> state.getValue(FACING);
        };
    }

    @Override
    public boolean canSurvive(BlockState state, World level, BlockPos pos) {
        Direction side = supportSide(state);
        return side == Direction.UP ? BlockLogic.canSupportCenter(level, pos.above(), Direction.DOWN)
            : FaceAttachedHorizontalDirectionalBlock.canAttach(level, pos, side);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        BellAttachType attachment = state.getValue(ATTACHMENT);
        Direction support = supportSide(state);
        if (direction == support && attachment != BellAttachType.DOUBLE_WALL && !state.canSurvive(level, pos))
            return Blocks.AIR.defaultBlockState();
        if (direction.getAxis() == state.getValue(FACING)
            .getAxis()) {
            boolean sturdy = neighborState.isFaceSturdy(level, neighborPos, direction.getOpposite());
            // Entre duas paredes, perder uma deixa o sino preso na outra; ganhar a que faltava o prende nas duas.
            if (attachment == BellAttachType.DOUBLE_WALL && !sturdy)
                return state.setValue(ATTACHMENT, BellAttachType.SINGLE_WALL)
                    .setValue(FACING, direction.getOpposite());
            if (attachment == BellAttachType.SINGLE_WALL && direction == support.getOpposite() && sturdy)
                return state.setValue(ATTACHMENT, BellAttachType.DOUBLE_WALL);
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void neighborChanged(BlockState state, World level, BlockPos pos, Block block, BlockPos fromPos,
        boolean isMoving) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED)) return;
        if (powered) attemptToRing(level, pos, null);
        level.setBlock(pos, state.setValue(POWERED, powered), 3);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, World level, BlockPos pos, EntityPlayer player,
        BlockHitResult hit) {
        return onHit(level, state, hit, player, true) ? InteractionResult.sidedSuccess(level.isRemote)
            : InteractionResult.PASS;
    }

    /** @param checkHit {@code false} toca de qualquer lado */
    public boolean onHit(World level, BlockState state, BlockHitResult hit, EntityPlayer player, boolean checkHit) {
        Direction side = hit.getDirection();
        BlockPos pos = hit.getBlockPos();
        if (checkHit && !isProperHit(state, side, hit.getLocation().y - pos.getY())) return false;
        attemptToRing(player, level, pos, side);
        return true;
    }

    private boolean isProperHit(BlockState state, Direction side, double height) {
        if (side.getAxis() == Direction.Axis.Y || height > HIGHEST_HIT) return false;
        boolean alongFacing = state.getValue(FACING)
            .getAxis() == side.getAxis();
        return switch (state.getValue(ATTACHMENT)) {
            case FLOOR -> alongFacing;
            case SINGLE_WALL, DOUBLE_WALL -> !alongFacing;
            case CEILING -> true;
        };
    }

    public boolean attemptToRing(World level, BlockPos pos, Direction direction) {
        return attemptToRing(null, level, pos, direction);
    }

    /** @param direction de onde veio a batida, ou {@code null} para balançar na direção do próprio bloco */
    public boolean attemptToRing(Entity source, World level, BlockPos pos, Direction direction) {
        TileEntity be = level.getBlockEntity(pos);
        if (level.isRemote || !(be instanceof Ringable bell)) return false;
        bell.onHit(
            direction != null ? direction
                : level.getBlockState(pos)
                    .getValue(FACING));
        level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2, 1);
        return true;
    }

    @Override
    public void onProjectileHit(World level, BlockState state, BlockHitResult hit, Projectile projectile) {
        onHit(level, state, hit, projectile.getOwner() instanceof EntityPlayer player ? player : null, true);
    }

    @Override
    public TileEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BellBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends TileEntity> BlockEntityTicker<T> getTicker(World level, BlockState state, BlockEntityType<T> type) {
        BlockEntityTicker<BellBlockEntity> ticker = BellBlockEntity::tick;
        return type == BlockEntityType.BELL ? (BlockEntityTicker<T>) ticker : null;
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
