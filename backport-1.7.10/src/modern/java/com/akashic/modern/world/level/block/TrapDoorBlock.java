package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockSetType;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import com.akashic.modern.world.level.block.state.properties.Half;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLadder;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Alçapão. */
public class TrapDoorBlock extends HorizontalDirectionalBlock implements com.akashic.modern.world.level.block.kind.TrapDoorBlock, SimpleWaterloggedBlock {

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected static final VoxelShape EAST_OPEN_AABB = Shapes.box16(0, 0, 0, 3, 16, 16);
    protected static final VoxelShape WEST_OPEN_AABB = Shapes.box16(13, 0, 0, 16, 16, 16);
    protected static final VoxelShape SOUTH_OPEN_AABB = Shapes.box16(0, 0, 0, 16, 16, 3);
    protected static final VoxelShape NORTH_OPEN_AABB = Shapes.box16(0, 0, 13, 16, 16, 16);
    protected static final VoxelShape BOTTOM_AABB = Shapes.box16(0, 0, 0, 16, 3, 16);
    protected static final VoxelShape TOP_AABB = Shapes.box16(0, 13, 0, 16, 16, 16);

    private final BlockSetType type;

    public TrapDoorBlock(BlockSetType type, Properties properties) {
        super(properties.sound(type.soundType()));
        this.type = type;
        registerDefaultState(
            defaultBlockState().setValue(FACING, Direction.NORTH)
                .setValue(OPEN, false)
                .setValue(HALF, Half.BOTTOM)
                .setValue(POWERED, false)
                .setValue(WATERLOGGED, false));
    }

    protected BlockSetType getType() {
        return type;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(FACING, OPEN, HALF, POWERED, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        if (!state.getValue(OPEN)) return state.getValue(HALF) == Half.TOP ? TOP_AABB : BOTTOM_AABB;
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH_OPEN_AABB;
            case WEST -> WEST_OPEN_AABB;
            case EAST -> EAST_OPEN_AABB;
            default -> NORTH_OPEN_AABB;
        };
    }

    @Override
    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return type == PathComputationType.WATER ? state.isWaterlogged() : state.getValue(OPEN);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, World level, BlockPos pos, EntityPlayer player,
        BlockHitResult hit) {
        if (!type.canOpenByHand()) return InteractionResult.PASS;
        BlockState toggled = state.cycle(OPEN);
        level.setBlock(pos, toggled, 2);
        playSound(player, level, pos, toggled.getValue(OPEN));
        return InteractionResult.sidedSuccess(level.isRemote);
    }

    protected void playSound(EntityPlayer player, World level, BlockPos pos, boolean open) {
        level.playSound(
            player,
            pos,
            open ? type.trapdoorOpen() : type.trapdoorClose(),
            SoundSource.BLOCKS,
            1,
            level.rand.nextFloat() * 0.1F + 0.9F);
    }

    @Override
    public void neighborChanged(BlockState state, World level, BlockPos pos, Block block, BlockPos fromPos,
        boolean isMoving) {
        if (level.isRemote) return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED)) return;
        if (state.getValue(OPEN) != powered) {
            state = state.setValue(OPEN, powered);
            playSound(null, level, pos, powered);
        }
        level.setBlock(pos, state.setValue(POWERED, powered), 2);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        World level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        FluidState fluid = level.getFluidState(pos);
        Direction face = context.getClickedFace();
        BlockState state = defaultBlockState();
        if (!context.replacingClickedOnBlock() && face.getAxis()
            .isHorizontal())
            state = state.setValue(FACING, face)
                .setValue(HALF, context.getClickLocation().y - pos.getY() > 0.5 ? Half.TOP : Half.BOTTOM);
        else state = state.setValue(
            FACING,
            context.getHorizontalDirection()
                .getOpposite())
            .setValue(HALF, face == Direction.UP ? Half.BOTTOM : Half.TOP);
        if (level.hasNeighborSignal(pos)) state = state.setValue(OPEN, true)
            .setValue(POWERED, true);
        return state.setValue(WATERLOGGED, fluid.is(Fluids.WATER));
    }

    /** Aberto em cima de uma escada de mão virada para o mesmo lado, serve de degrau. */
    @Override
    public boolean isLadder(IBlockAccess level, int x, int y, int z, EntityLivingBase entity) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        if (!state.is(this) || !state.getValue(OPEN)) return false;
        BlockState below = level.getBlockState(pos.below());
        if (below.getBlock() instanceof LadderBlock) return below.getValue(FACING) == state.getValue(FACING);
        return below.getBlock() instanceof BlockLadder
            && Direction.from3DDataValue(below.getMeta()) == state.getValue(FACING);
    }
}
