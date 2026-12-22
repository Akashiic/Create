package com.simibubi.create.content.kinetics.waterwheel;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.levelWrappers.WrappedLevel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.core.Direction.AxisDirection;
import net.minecraft.world.WorldServer;
import java.util.Random;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.ItemInteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;

public class WaterWheelBlock extends DirectionalKineticBlock implements IBE<WaterWheelBlockEntity> {

	public WaterWheelBlock(Properties properties) {
		super(properties);
	}

	@Override
	public boolean canSurvive(BlockState state, World worldIn, BlockPos pos) {
		for (Direction direction : Iterate.directions) {
			BlockPos neighbourPos = pos.relative(direction);
			BlockState neighbourState = worldIn.getBlockState(neighbourPos);
			if (!AllBlocks.WATER_WHEEL.has(neighbourState))
				continue;
			Axis axis = state.getValue(FACING)
				.getAxis();
			if (neighbourState.getValue(FACING)
				.getAxis() != axis || axis != direction.getAxis())
				return false;
		}
		return true;
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, World level, BlockPos pos, EntityPlayer player, InteractionHand hand, BlockHitResult hitResult) {
		return onBlockEntityUseItemOn(level, pos, wwt -> wwt.applyMaterialIfValid(stack));
	}

	@Override
	public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, World worldIn,
		BlockPos currentPos, BlockPos facingPos) {
		if (worldIn instanceof WrappedLevel)
			return stateIn;
		if (worldIn.isRemote)
			return stateIn;
		if (!worldIn.getBlockTicks()
			.hasScheduledTick(currentPos, this))
			worldIn.scheduleTick(currentPos, this, 1);
		return stateIn;
	}

	@Override
	public void onPlace(BlockState state, World worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
		super.onPlace(state, worldIn, pos, oldState, isMoving);
		if (worldIn.isRemote)
			return;
		if (!worldIn.getBlockTicks()
			.hasScheduledTick(pos, this))
			worldIn.scheduleTick(pos, this, 1);
	}

	@Override
	public void tick(BlockState pState, WorldServer pLevel, BlockPos pPos, Random pRandom) {
		withBlockEntityDo(pLevel, pPos, WaterWheelBlockEntity::determineAndApplyFlowScore);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		state.setValue(FACING, Direction.get(AxisDirection.POSITIVE, state.getValue(FACING)
			.getAxis()));
		return state;
	}

	@Override
	public boolean hasShaftTowards(World world, BlockPos pos, BlockState state, Direction face) {
		return state.getValue(FACING)
			.getAxis() == face.getAxis();
	}

	@Override
	public Axis getRotationAxis(BlockState state) {
		return state.getValue(FACING)
			.getAxis();
	}

	@Override
	public float getParticleTargetRadius() {
		return 1.125f;
	}

	@Override
	public float getParticleInitialRadius() {
		return 1f;
	}

	@Override
	public boolean hideStressImpact() {
		return true;
	}

	@Override
	public Class<WaterWheelBlockEntity> getBlockEntityClass() {
		return WaterWheelBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends WaterWheelBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.WATER_WHEEL.get();
	}

	@Override
	public boolean isFlammable(BlockState state, IBlockAccess level, BlockPos pos, Direction direction) {
		return false;
	}

}
