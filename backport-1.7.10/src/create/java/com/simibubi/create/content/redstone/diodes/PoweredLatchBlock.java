package com.simibubi.create.content.redstone.diodes;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.world.WorldServer;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import java.util.Random;
import com.akashic.modern.world.ItemInteractionResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.RedStoneWireBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition.Builder;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.ticks.TickPriority;
import com.akashic.modern.ext.LevelExt;

public class PoweredLatchBlock extends ToggleLatchBlock {

	public static BooleanProperty POWERED_SIDE = BooleanProperty.create("powered_side");

	public PoweredLatchBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(POWERED_SIDE, false));
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder.add(POWERED_SIDE));
	}

	@Override
	protected void checkTickOnNeighbor(World worldIn, BlockPos pos, BlockState state) {
		boolean back = state.getValue(POWERED);
		boolean shouldBack = shouldTurnOn(worldIn, pos, state);
		boolean side = state.getValue(POWERED_SIDE);
		boolean shouldSide = isPoweredOnSides(worldIn, pos, state);

		TickPriority tickpriority = TickPriority.HIGH;
		if (this.shouldPrioritize(worldIn, pos, state))
			tickpriority = TickPriority.EXTREMELY_HIGH;
		else if (side || back)
			tickpriority = TickPriority.VERY_HIGH;

		if (worldIn.getBlockTicks()
			.willTickThisTick(pos, this))
			return;
		if (back != shouldBack || side != shouldSide)
			worldIn.scheduleTick(pos, this, this.getDelay(state), tickpriority);
	}

	protected boolean isPoweredOnSides(World worldIn, BlockPos pos, BlockState state) {
		Direction direction = state.getValue(FACING);
		Direction left = direction.getClockWise();
		Direction right = direction.getCounterClockWise();

		for (Direction d : new Direction[] { left, right }) {
			BlockPos blockpos = pos.relative(d);
			int i = worldIn.getSignal(blockpos, d);
			if (i > 0)
				return true;
			BlockState blockstate = worldIn.getBlockState(blockpos);
			if (blockstate.getBlock() == Blocks.REDSTONE_WIRE && blockstate.getValue(RedStoneWireBlock.POWER) > 0)
				return true;
		}
		return false;
	}

	@Override
	public void tick(BlockState state, WorldServer worldIn, BlockPos pos, Random random) {
		boolean back = state.getValue(POWERED);
		boolean shouldBack = this.shouldTurnOn(worldIn, pos, state);
		boolean side = state.getValue(POWERED_SIDE);
		boolean shouldSide = isPoweredOnSides(worldIn, pos, state);
		BlockState stateIn = state;

		if (back != shouldBack) {
			state = state.setValue(POWERED, shouldBack);
			if (shouldBack)
				state = state.setValue(POWERING, true);
			else if (side)
				state = state.setValue(POWERING, false);
		}

		if (side != shouldSide) {
			state = state.setValue(POWERED_SIDE, shouldSide);
			if (shouldSide)
				state = state.setValue(POWERING, false);
			else if (back)
				state = state.setValue(POWERING, true);
		}

		if (state != stateIn)
			worldIn.setBlock(pos, state, LevelExt.UPDATE_CLIENTS);
	}

	@Override
	protected ItemInteractionResult activated(World worldIn, BlockPos pos, BlockState state) {
		if (state.getValue(POWERED) != state.getValue(POWERED_SIDE))
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (!worldIn.isRemote) {
			float f = !state.getValue(POWERING) ? 0.6F : 0.5F;
			worldIn.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, f);
			worldIn.setBlock(pos, state.cycle(POWERING), LevelExt.UPDATE_CLIENTS);
		}
		return ItemInteractionResult.SUCCESS;
	}

	@Override
	public boolean canConnectRedstone(BlockState state, IBlockAccess world, BlockPos pos, Direction side) {
		if (side == null)
			return false;
		return side.getAxis()
			.isHorizontal();
	}

}
