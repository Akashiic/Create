package com.simibubi.create.content.redstone;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.redstone.diodes.BrassDiodeBlock;

import net.createmod.catnip.data.Iterate;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.BlockPos.MutableBlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.world.WorldServer;
import java.util.Random;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition.Builder;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.world.level.block.ModernBlock;

public class RoseQuartzLampBlock extends ModernBlock implements IWrenchable {

	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	public static final BooleanProperty POWERING = BrassDiodeBlock.POWERING;
	public static final BooleanProperty ACTIVATE = BooleanProperty.create("activate");

	public RoseQuartzLampBlock(Properties p_49795_) {
		super(p_49795_);
		registerDefaultState(defaultBlockState().setValue(POWERED, false)
			.setValue(POWERING, false)
			.setValue(ACTIVATE, false));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext pContext) {
		BlockState stateForPlacement = super.getStateForPlacement(pContext);
		return stateForPlacement.setValue(POWERED, pContext.getLevel()
			.hasNeighborSignal(pContext.getClickedPos()));
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
		super.createBlockStateDefinition(pBuilder.add(POWERED, POWERING, ACTIVATE));
	}

	@Override
    public boolean shouldCheckWeakPower(BlockState state, SignalGetter level, BlockPos pos, Direction side) {
        return false;
    }

	@Override
	public void neighborChanged(BlockState pState, World pLevel, BlockPos pPos, Block pBlock, BlockPos pFromPos,
		boolean pIsMoving) {
		if (pLevel.isRemote)
			return;

		boolean isPowered = pState.getValue(POWERED);
		if (isPowered == pLevel.hasNeighborSignal(pPos))
			return;
		if (isPowered) {
			pLevel.setBlock(pPos, pState.cycle(POWERED), LevelExt.UPDATE_CLIENTS);
			return;
		}

		forEachInCluster(pLevel, pPos, (currentPos, currentState) -> {
			pLevel.setBlock(currentPos, currentState.setValue(POWERING, false), LevelExt.UPDATE_CLIENTS);
			scheduleActivation(pLevel, currentPos);
		});

		pLevel.setBlock(pPos, pState.setValue(POWERED, true)
			.setValue(POWERING, true)
			.setValue(ACTIVATE, true), LevelExt.UPDATE_CLIENTS);
		pLevel.updateNeighborsAt(pPos, this);
		scheduleActivation(pLevel, pPos);
	}

	private void scheduleActivation(World pLevel, BlockPos pPos) {
		if (!pLevel.getBlockTicks()
			.hasScheduledTick(pPos, this))
			pLevel.scheduleTick(pPos, this, 1);
	}

	private void forEachInCluster(World pLevel, BlockPos pPos, BiConsumer<BlockPos, BlockState> callback) {
		List<BlockPos> frontier = new LinkedList<>();
		Set<BlockPos> visited = new HashSet<>();
		frontier.add(pPos);
		visited.add(pPos);

		while (!frontier.isEmpty()) {
			BlockPos pos = frontier.remove(0);
			for (Direction d : Iterate.directions) {
				BlockPos currentPos = pos.relative(d);
				if (currentPos.distManhattan(pPos) > 16)
					continue;
				if (!visited.add(currentPos))
					continue;
				BlockState currentState = pLevel.getBlockState(currentPos);
				if (!currentState.is(this))
					continue;
				callback.accept(currentPos, currentState);
				frontier.add(currentPos);
			}
		}
	}

	@Override
	public boolean isSignalSource(BlockState pState) {
		return true;
	}

	@Override
	public int getSignal(BlockState pState, IBlockAccess pLevel, BlockPos pPos, Direction pDirection) {
		if (pDirection == null)
			return 0;
		BlockState toState = pLevel.getBlockState(pPos.relative(pDirection.getOpposite()));
		if (toState.is(this))
			return 0;
		if (toState.is(Blocks.COMPARATOR))
			return getDistanceToPowered(pLevel, pPos, pDirection);
//		if (toState.is(Blocks.REDSTONE_WIRE))
//			return 0;
		return pState.getValue(POWERING) ? 15 : 0;
	}

	private int getDistanceToPowered(IBlockAccess level, BlockPos pos, Direction column) {
		MutableBlockPos currentPos = pos.mutable();
		for (int power = 15; power > 0; power--) {
			BlockState blockState = level.getBlockState(currentPos);
			if (!blockState.is(this))
				return 0;
			if (blockState.getValue(POWERING))
				return power;
			currentPos.move(column);
		}
		return 0;
	}

	@Override
	public void tick(BlockState pState, WorldServer pLevel, BlockPos pPos, Random pRand) {
		boolean wasPowering = pState.getValue(POWERING);
		boolean shouldBePowering = pState.getValue(ACTIVATE);

		if (wasPowering || shouldBePowering) {
			pLevel.setBlock(pPos, pState.setValue(ACTIVATE, false)
				.setValue(POWERING, shouldBePowering), LevelExt.UPDATE_CLIENTS);
		}

		pLevel.updateNeighborsAt(pPos, this);
	}

	@Override
	public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
		return originalState.cycle(POWERING);
	}

	@Override
	public InteractionResult onWrenched(BlockState state, UseOnContext context) {
		InteractionResult onWrenched = IWrenchable.super.onWrenched(state, context);
		if (!onWrenched.consumesAction())
			return onWrenched;

		forEachInCluster(context.getLevel(), context.getClickedPos(), (currentPos, currentState) -> context.getLevel()
			.updateNeighborsAt(currentPos, this));
		return onWrenched;
	}

}
