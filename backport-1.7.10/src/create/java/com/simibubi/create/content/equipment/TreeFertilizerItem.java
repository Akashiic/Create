package com.simibubi.create.content.equipment;

import net.createmod.catnip.levelWrappers.PlacementSimulationServerLevel;
import com.akashic.modern.core.BlockPos;
import net.minecraft.world.WorldServer;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.item.BoneMealItem;
import net.minecraft.item.Item;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.BonemealableBlock;
import com.akashic.modern.world.level.block.MangrovePropaguleBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;

public class TreeFertilizerItem extends ModernItem {

	public TreeFertilizerItem(ItemProperties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		BlockState state = context.getLevel()
			.getBlockState(context.getClickedPos());
		Block block = state.getBlock();
		if (block instanceof BonemealableBlock bonemealableBlock && state.is(BlockTags.SAPLINGS)) {

			if (state.getOptionalValue(MangrovePropaguleBlock.HANGING)
				.orElse(false))
				return InteractionResult.PASS;

			if (context.getLevel().isRemote) {
				BoneMealItem.addGrowthParticles(context.getLevel(), context.getClickedPos(), 100);
				return InteractionResult.SUCCESS;
			}

			BlockPos saplingPos = context.getClickedPos();
			TreesDreamWorld world = new TreesDreamWorld((WorldServer) context.getLevel(), saplingPos);

			for (BlockPos pos : BlockPos.betweenClosed(-1, 0, -1, 1, 0, 1)) {
				if (context.getLevel()
					.getBlockState(saplingPos.offset(pos))
					.getBlock() == block)
					world.setBlockAndUpdate(pos.above(10), withStage(state, 1));
			}

			bonemealableBlock.performBonemeal(world, world.rand, BlockPos.ZERO.above(10),
					withStage(state, 1));

			for (BlockPos pos : world.blocksAdded.keySet()) {
				BlockPos actualPos = pos.offset(saplingPos).below(10);
				BlockState newState = world.blocksAdded.get(pos);
				BlockState oldState = context.getLevel().getBlockState(actualPos);

				// Don't replace Bedrock
				if (oldState.getDestroySpeed(context.getLevel(), actualPos) == -1)
					continue;
				// Don't replace solid blocks with leaves
				if (!newState.isRedstoneConductor(world, pos)
					&& !oldState.getCollisionShape(context.getLevel(), actualPos)
						.isEmpty())
					continue;

				// Don't drop blocks that are: unchanged, the same as the fertilized sapling,
				// or normally replaceable by trees without dropping an item
				boolean shouldDrop = !(oldState.getBlock() == block ||
					oldState.getBlock() == newState.getBlock() ||
					oldState.is(BlockTags.REPLACEABLE_BY_TREES) ||
					oldState.is(BlockTags.MANGROVE_ROOTS_CAN_GROW_THROUGH) ||
					oldState.is(BlockTags.MANGROVE_LOGS_CAN_GROW_THROUGH));

				context.getLevel().destroyBlock(actualPos, shouldDrop);
				context.getLevel()
					.setBlockAndUpdate(actualPos, newState);
			}

			if (context.getPlayer() != null && !context.getPlayer()
				.isCreative())
				context.getItemInHand()
					.shrink(1);
			return InteractionResult.SUCCESS;

		}

		return super.useOn(context);
	}

	private BlockState withStage(BlockState original, int stage) {
		if (!original.hasProperty(BlockStateProperties.STAGE))
			return original;
		return original.setValue(BlockStateProperties.STAGE, stage);
	}

	private static class TreesDreamWorld extends PlacementSimulationServerLevel {
		private final BlockState soil;

		protected TreesDreamWorld(WorldServer wrapped, BlockPos saplingPos) {
			super(wrapped);
			BlockState stateUnderSapling = wrapped.getBlockState(saplingPos.below());

			// Tree features don't seem to succeed with mud as soil
			if (stateUnderSapling.is(BlockTags.DIRT))
				stateUnderSapling = Blocks.DIRT.defaultBlockState();

			soil = stateUnderSapling;
		}

		@Override
		public BlockState getBlockState(BlockPos pos) {
			if (pos.getY() <= 9)
				return soil;
			return super.getBlockState(pos);
		}

		@Override
		public boolean setBlock(BlockPos pos, BlockState newState, int flags) {
			if (newState.getBlock() == Blocks.PODZOL)
				return true;
			return super.setBlock(pos, newState, flags);
		}
	}

}
