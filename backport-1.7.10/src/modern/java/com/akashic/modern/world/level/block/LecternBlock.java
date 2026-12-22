package com.akashic.modern.world.level.block;

import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.tags.ItemTags;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.ItemInteractionResult;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.entity.LecternBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/**
 * Atril, que o 1.7.10 não tem. Mostra um livro a vários leitores, dá um pulso de redstone a cada página virada e diz ao
 * comparador em que altura do livro está.
 */
public class LecternBlock extends ModernBlock implements EntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty HAS_BOOK = BlockStateProperties.HAS_BOOK;

    private static final double THIRD = 13 / 3D;
    private static final VoxelShape STAND = Shapes.or(Shapes.box16(0, 0, 0, 16, 2, 16), Shapes.box16(4, 2, 4, 12, 14, 12));
    private static final VoxelShape COLLISION = Shapes.or(STAND, Shapes.box16(0, 15, 0, 16, 15, 16));
    // O tampo inclinado vira três degraus, mais baixos do lado de quem lê.
    private static final VoxelShape NORTH_SHAPE = Shapes.or(
        STAND,
        Shapes.box16(0, 10, 1, 16, 14, 1 + THIRD),
        Shapes.box16(0, 12, 1 + THIRD, 16, 16, 1 + 2 * THIRD),
        Shapes.box16(0, 14, 1 + 2 * THIRD, 16, 18, 14));
    private static final VoxelShape SOUTH_SHAPE = Shapes.or(
        STAND,
        Shapes.box16(0, 10, 15 - THIRD, 16, 14, 15),
        Shapes.box16(0, 12, 15 - 2 * THIRD, 16, 16, 15 - THIRD),
        Shapes.box16(0, 14, 2, 16, 18, 15 - 2 * THIRD));
    private static final VoxelShape WEST_SHAPE = Shapes.or(
        STAND,
        Shapes.box16(1, 10, 0, 1 + THIRD, 14, 16),
        Shapes.box16(1 + THIRD, 12, 0, 1 + 2 * THIRD, 16, 16),
        Shapes.box16(1 + 2 * THIRD, 14, 0, 14, 18, 16));
    private static final VoxelShape EAST_SHAPE = Shapes.or(
        STAND,
        Shapes.box16(15 - THIRD, 10, 0, 15, 14, 16),
        Shapes.box16(15 - 2 * THIRD, 12, 0, 15 - THIRD, 16, 16),
        Shapes.box16(2, 14, 0, 15 - 2 * THIRD, 18, 16));

    public LecternBlock(Properties properties) {
        super(properties);
        registerDefaultState(
            defaultBlockState().setValue(FACING, Direction.NORTH)
                .setValue(POWERED, false)
                .setValue(HAS_BOOK, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(FACING, POWERED, HAS_BOOK);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH_SHAPE;
            case WEST -> WEST_SHAPE;
            case EAST -> EAST_SHAPE;
            default -> NORTH_SHAPE;
        };
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return COLLISION;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, IBlockAccess level, BlockPos pos) {
        return STAND;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(
            FACING,
            context.getHorizontalDirection()
                .getOpposite());
    }

    @Override
    public TileEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LecternBlockEntity(pos, state);
    }

    /** Põe em um atril vazio um livro de {@code stack}. */
    public static boolean tryPlaceBook(EntityLivingBase entity, World level, BlockPos pos, BlockState state,
        ItemStack stack) {
        if (state.getValue(HAS_BOOK)) return false;
        if (!level.isRemote && level.getBlockEntity(pos) instanceof LecternBlockEntity lectern) {
            ItemStack book = stack.copyWithCount(1);
            stack.consume(1, entity);
            lectern.setBook(book, entity instanceof EntityPlayer player ? player : null);
            resetBookState(entity, level, pos, state, true);
            level.playSound(null, pos, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1, 1);
        }
        return true;
    }

    public static void resetBookState(Entity entity, World level, BlockPos pos, BlockState state, boolean hasBook) {
        level.setBlock(
            pos,
            state.setValue(POWERED, false)
                .setValue(HAS_BOOK, hasBook),
            3);
        updateBelow(level, pos, state);
    }

    public static void signalPageChange(World level, BlockPos pos, BlockState state) {
        changePowered(level, pos, state, true);
        level.scheduleTick(pos, state.getBlock(), 2);
        level.playSound(
            null,
            pos,
            SoundEvents.BOOK_PAGE_TURN,
            SoundSource.BLOCKS,
            1,
            level.rand.nextFloat() * 0.1F + 0.9F);
    }

    private static void changePowered(World level, BlockPos pos, BlockState state, boolean powered) {
        level.setBlock(pos, state.setValue(POWERED, powered), 3);
        updateBelow(level, pos, state);
    }

    /** O sinal forte alimenta o bloco de baixo, que precisa saber quando ele muda. */
    private static void updateBelow(World level, BlockPos pos, BlockState state) {
        level.updateNeighborsAt(pos.below(), state.getBlock());
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, World level, BlockPos pos,
        EntityPlayer player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(HAS_BOOK)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.is(ItemTags.LECTERN_BOOKS))
            return tryPlaceBook(player, level, pos, state, stack) ? ItemInteractionResult.sidedSuccess(level.isRemote)
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        return stack.isEmpty() && hand == InteractionHand.MAIN_HAND
            ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, World level, BlockPos pos, EntityPlayer player,
        BlockHitResult hit) {
        if (!state.getValue(HAS_BOOK)) return InteractionResult.CONSUME;
        if (!level.isRemote && level.getBlockEntity(pos) instanceof LecternBlockEntity lectern) player.openMenu(lectern);
        return InteractionResult.sidedSuccess(level.isRemote);
    }

    /** O livro salta para o lado de quem lê. */
    private static void popBook(BlockState state, World level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof LecternBlockEntity lectern) || !lectern.hasBook()) return;
        Direction facing = state.getValue(FACING);
        EntityItem item = new EntityItem(
            level,
            pos.getX() + 0.5 + 0.25 * facing.getStepX(),
            pos.getY() + 1,
            pos.getZ() + 0.5 + 0.25 * facing.getStepZ(),
            lectern.getBook()
                .copy());
        item.delayBeforeCanPickup = 10;
        level.spawnEntityInWorld(item);
        lectern.clearContent();
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, World level, BlockPos pos) {
        return state.getValue(HAS_BOOK) && level.getBlockEntity(pos) instanceof LecternBlockEntity lectern
            ? lectern.getRedstoneSignal()
            : 0;
    }

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.is(newState.getBlock())) return;
        if (state.getValue(HAS_BOOK) && !level.isRemote) popBook(state, level, pos);
        super.onRemove(state, level, pos, newState, isMoving);
        if (state.getValue(POWERED)) updateBelow(level, pos, state);
    }

    @Override
    public void tick(BlockState state, WorldServer level, BlockPos pos, Random random) {
        changePowered(level, pos, state, false);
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
        return side == Direction.UP ? getSignal(state, level, pos, side) : 0;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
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
