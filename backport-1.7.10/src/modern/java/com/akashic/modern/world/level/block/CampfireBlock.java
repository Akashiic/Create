package com.akashic.modern.world.level.block;

import java.util.Optional;
import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.ext.LivingEntityExt;
import com.akashic.modern.neoforge.common.ItemAbilities;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.world.Containers;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.ItemInteractionResult;
import com.akashic.modern.world.entity.projectile.Projectile;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.item.crafting.CampfireCookingRecipe;
import com.akashic.modern.world.item.crafting.RecipeHolder;
import com.akashic.modern.world.level.block.entity.BlockEntityTicker;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.entity.CampfireBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.shapes.BooleanOp;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/** Fogueira, que o 1.7.10 não tem. Queima quem pisa, apaga na água e solta fumaça alta sobre um fardo de feno. */
public class CampfireBlock extends ModernBlock implements EntityBlock, SimpleWaterloggedBlock {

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
    public TileEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CampfireBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends TileEntity> BlockEntityTicker<T> getTicker(World level, BlockState state, BlockEntityType<T> type) {
        if (type != BlockEntityType.CAMPFIRE) return null;
        BlockEntityTicker<CampfireBlockEntity> ticker = level.isRemote ? CampfireBlockEntity::particleTick
            : CampfireBlockEntity::serverTick;
        return (BlockEntityTicker<T>) ticker;
    }

    /**
     * Comida vai para o fogo; isqueiro e bola de fogo acendem; pá apaga. No jogo moderno acender e apagar são do item, mas
     * o 1.7.10 pergunta primeiro ao bloco.
     */
    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, World level, BlockPos pos,
        EntityPlayer player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof CampfireBlockEntity campfire) {
            Optional<RecipeHolder<CampfireCookingRecipe>> recipe = campfire.getCookableRecipe(stack);
            if (recipe.isPresent()) {
                int time = recipe.get()
                    .value()
                    .getCookingTime();
                return !level.isRemote && campfire.placeFood(player, stack, time) ? ItemInteractionResult.SUCCESS
                    : ItemInteractionResult.CONSUME;
            }
        }
        if (stack.isEmpty() || !player.mayBuild()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        boolean flint = stack.is(Items.flint_and_steel);
        if (canLight(state) && (flint || stack.is(Items.fire_charge))) {
            level.playSound(
                player,
                pos,
                flint ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRECHARGE_USE,
                SoundSource.BLOCKS,
                1,
                level.rand.nextFloat() * 0.4F + 0.8F);
            level.setBlock(pos, state.setValue(LIT, true), 11);
            if (flint) stack.hurtAndBreak(1, player, LivingEntityExt.getSlotForHand(hand));
            else stack.consume(1, player);
            return ItemInteractionResult.sidedSuccess(level.isRemote);
        }
        if (isLitCampfire(state) && stack.canPerformAction(ItemAbilities.SHOVEL_DOUSE)) {
            if (!level.isRemote) level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F);
            dowse(player, level, pos, state);
            level.setBlock(pos, state.setValue(LIT, false), 11);
            stack.hurtAndBreak(1, player, LivingEntityExt.getSlotForHand(hand));
            return ItemInteractionResult.sidedSuccess(level.isRemote);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void onProjectileHit(World level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (!level.isRemote && ((Entity) projectile).isBurning() && canLight(state))
            level.setBlock(hit.getBlockPos(), state.setValue(LIT, true), 11);
    }

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.is(newState.getBlock())) return;
        if (level.getBlockEntity(pos) instanceof CampfireBlockEntity campfire)
            Containers.dropContents(level, pos, campfire.getItems());
        super.onRemove(state, level, pos, newState, isMoving);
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
        if (level.isRemote) for (int i = 0; i < 20; i++) makeParticles(level, pos, state.getValue(SIGNAL_FIRE), true);
    }

    /**
     * Solta uma baforada.
     *
     * @param signal se sobe alto, como sobre um fardo de feno
     * @param extra  se solta também a fumaça rala de quem apaga
     */
    public static void makeParticles(World level, BlockPos pos, boolean signal, boolean extra) {
        Random random = level.rand;
        level.addAlwaysVisibleParticle(
            signal ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE,
            true,
            pos.getX() + 0.5 + spread(random, 3),
            pos.getY() + random.nextDouble() + random.nextDouble(),
            pos.getZ() + 0.5 + spread(random, 3),
            0,
            0.07,
            0);
        if (extra) level.addParticle(
            ParticleTypes.SMOKE,
            pos.getX() + 0.5 + spread(random, 4),
            pos.getY() + 0.4,
            pos.getZ() + 0.5 + spread(random, 4),
            0,
            0.005,
            0);
    }

    private static double spread(Random random, int part) {
        return random.nextDouble() / part * (random.nextBoolean() ? 1 : -1);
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
