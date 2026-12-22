package com.simibubi.create.content.contraptions.actors.seat;

import java.util.List;

import javax.annotation.Nullable;

import com.google.common.base.Optional;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllShapes;
import com.simibubi.create.AllTags.AllEntityTags;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.ItemInteractionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityLiving;
import com.akashic.modern.world.entity.TamableAnimal;
import com.akashic.modern.world.entity.monster.Shulker;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.DyeColor;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition.Builder;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.level.pathfinder.PathType;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.EntityCollisionContext;
import com.akashic.modern.world.phys.shapes.VoxelShape;

import com.akashic.modern.neoforge.common.util.FakePlayer;
import com.akashic.modern.world.level.block.ModernBlock;
public class SeatBlock extends ModernBlock implements ProperWaterloggedBlock {

	protected final DyeColor color;

	public SeatBlock(Properties properties, DyeColor color) {
		super(properties);
		this.color = color;
		registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false));
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
		super.createBlockStateDefinition(pBuilder.add(WATERLOGGED));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext pContext) {
		return withWater(super.getStateForPlacement(pContext), pContext);
	}

	@Override
	public BlockState updateShape(BlockState pState, Direction pDirection, BlockState pNeighborState,
								  World pLevel, BlockPos pCurrentPos, BlockPos pNeighborPos) {
		updateWater(pLevel, pState, pCurrentPos);
		return pState;
	}

	@Override
	public FluidState getFluidState(BlockState pState) {
		return fluidState(pState);
	}

	@Override
	public void fallOn(World p_152426_, BlockState p_152427_, BlockPos p_152428_, Entity p_152429_, float p_152430_) {
		super.fallOn(p_152426_, p_152427_, p_152428_, p_152429_, p_152430_ * 0.5F);
	}

	@Override
	public void updateEntityAfterFallOn(IBlockAccess reader, Entity entity) {
		BlockPos pos = entity.blockPosition();
		if (entity instanceof EntityPlayer || !(entity instanceof EntityLivingBase) || !canBePickedUp(entity)
			|| isSeatOccupied(entity.level(), pos)) {
			if (entity.isSuppressingBounce()) {
				super.updateEntityAfterFallOn(reader, entity);
				return;
			}

			Vec3 vec3 = entity.getDeltaMovement();
			if (vec3.y < 0.0D) {
				double d0 = entity instanceof EntityLivingBase ? 1.0D : 0.8D;
				entity.setDeltaMovement(vec3.x, -vec3.y * (double) 0.66F * d0, vec3.z);
			}

			return;
		}
		if (reader.getBlockState(pos)
			.getBlock() != this)
			return;
		sitDown(entity.level(), pos, entity);
	}

	@Override
	public PathType getBlockPathType(BlockState state, IBlockAccess world, BlockPos pos, @Nullable EntityLiving entity) {
		return PathType.RAIL;
	}

	@Override
	public VoxelShape getShape(BlockState p_220053_1_, IBlockAccess p_220053_2_, BlockPos p_220053_3_,
							   CollisionContext p_220053_4_) {
		return AllShapes.SEAT;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState p_220071_1_, IBlockAccess p_220071_2_, BlockPos p_220071_3_,
										CollisionContext ctx) {
		if (ctx instanceof EntityCollisionContext ecc && ecc.getEntity() instanceof EntityPlayer player)
			return AllShapes.SEAT_COLLISION_PLAYERS;
		return AllShapes.SEAT_COLLISION;
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, World level, BlockPos pos, EntityPlayer player, InteractionHand hand, BlockHitResult hitResult) {
		if (player.isShiftKeyDown() || player instanceof FakePlayer)
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

		DyeColor color = DyeColor.getColor(stack);
		if (color != null && color != this.color) {
			if (level.isRemote)
				return ItemInteractionResult.SUCCESS;
			BlockState newState = BlockHelper.copyProperties(state, AllBlocks.SEATS.get(color)
				.getDefaultState());
			level.setBlockAndUpdate(pos, newState);
			return ItemInteractionResult.SUCCESS;
		}

		List<SeatEntity> seats = level.getEntitiesOfClass(SeatEntity.class, new AABB(pos));
		if (!seats.isEmpty()) {
			SeatEntity seatEntity = seats.get(0);
			List<Entity> passengers = seatEntity.getPassengers();
			if (!passengers.isEmpty() && passengers.get(0) instanceof EntityPlayer)
				return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
			if (!level.isRemote) {
				seatEntity.ejectPassengers();
				player.startRiding(seatEntity);
			}
			return ItemInteractionResult.SUCCESS;
		}

		if (level.isRemote)
			return ItemInteractionResult.SUCCESS;
		sitDown(level, pos, getLeashed(level, player).or(player));
		return ItemInteractionResult.SUCCESS;
	}

	public static boolean isSeatOccupied(World world, BlockPos pos) {
		return !world.getEntitiesOfClass(SeatEntity.class, new AABB(pos))
			.isEmpty();
	}

	public static Optional<Entity> getLeashed(World level, EntityPlayer player) {
		List<Entity> entities = player.level().getEntities((Entity) null, player.getBoundingBox()
			.inflate(10), e -> true);
		for (Entity e : entities)
			if (e instanceof EntityLiving mob && mob.getLeashHolder() == player && SeatBlock.canBePickedUp(e))
				return Optional.of(mob);
		return Optional.absent();
	}

	public static boolean canBePickedUp(Entity passenger) {
		if (passenger instanceof Shulker)
			return false;
		if (passenger instanceof EntityPlayer)
			return false;
		if (AllEntityTags.IGNORE_SEAT.matches(passenger))
			return false;
		if (!AllConfigs.server().logistics.seatHostileMobs.get() && !passenger.getType()
			.getCategory()
			.isFriendly())
			return false;
		return passenger instanceof EntityLivingBase;
	}

	public static void sitDown(World level, BlockPos pos, Entity entity) {
		if (level.isRemote)
			return;
		SeatEntity seat = new SeatEntity(level);
		seat.setPos(pos.getX() + .5, pos.getY(), pos.getZ() + .5);
		level.addFreshEntity(seat);
		entity.startRiding(seat, true);
		if (entity instanceof TamableAnimal ta)
			ta.setInSittingPose(true);
	}

	public DyeColor getColor() {
		return color;
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
		return false;
	}

}
