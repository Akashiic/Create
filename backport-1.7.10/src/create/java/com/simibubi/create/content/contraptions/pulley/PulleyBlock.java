package com.simibubi.create.content.contraptions.pulley;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.ItemInteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition.Builder;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.material.PushReaction;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import com.akashic.modern.world.level.block.ModernBlock;

public class PulleyBlock extends HorizontalAxisKineticBlock implements IBE<PulleyBlockEntity> {

	public PulleyBlock(Properties properties) {
		super(properties);
	}

	private static void onRopeBroken(World world, BlockPos pulleyPos) {
		TileEntity be = world.getBlockEntity(pulleyPos);
		if (be instanceof PulleyBlockEntity pulley) {
			pulley.initialOffset = 0;
			pulley.onLengthBroken();
		}
	}

	@Override
	public void onRemove(BlockState state, World worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
		super.onRemove(state, worldIn, pos, newState, isMoving);
		if (state.is(newState.getBlock()))
			return;
		if (worldIn.isRemote)
			return;
		BlockState below = worldIn.getBlockState(pos.below());
		if (below.getBlock() instanceof RopeBlockBase)
			worldIn.destroyBlock(pos.below(), true);
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, World level, BlockPos pos, EntityPlayer player, InteractionHand hand, BlockHitResult hitResult) {
		if (!player.mayBuild())
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (player.isShiftKeyDown())
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (stack.isEmpty()) {
            withBlockEntityDo(level, pos, be -> be.assembleNextTick = true);
			return ItemInteractionResult.SUCCESS;
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	@Override
	public Class<PulleyBlockEntity> getBlockEntityClass() {
		return PulleyBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends PulleyBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.ROPE_PULLEY.get();
	}

	private static class RopeBlockBase extends ModernBlock implements SimpleWaterloggedBlock {

		public RopeBlockBase(Properties properties) {
			super(properties);
			registerDefaultState(super.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
		}

		@Override
		protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
			return false;
		}

		@Override
		public PushReaction getPistonPushReaction(BlockState state) {
			return PushReaction.BLOCK;
		}

		@Override
		public ItemStack getCloneItemStack(BlockState state, HitResult target, World level, BlockPos pos,
										   EntityPlayer player) {
			return AllBlocks.ROPE_PULLEY.asStack();
		}

		@Override
		public void onRemove(BlockState state, World worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
			if (!isMoving && (!state.hasProperty(BlockStateProperties.WATERLOGGED) || !newState.hasProperty(BlockStateProperties.WATERLOGGED) || state.getValue(BlockStateProperties.WATERLOGGED) == newState.getValue(BlockStateProperties.WATERLOGGED))) {
				onRopeBroken(worldIn, pos.above());
				if (!worldIn.isRemote) {
					BlockState above = worldIn.getBlockState(pos.above());
					BlockState below = worldIn.getBlockState(pos.below());
					if (above.getBlock() instanceof RopeBlockBase)
						worldIn.destroyBlock(pos.above(), true);
					if (below.getBlock() instanceof RopeBlockBase)
						worldIn.destroyBlock(pos.below(), true);
				}
			}
			if (state.hasBlockEntity() && state.getBlock() != newState.getBlock()) {
				worldIn.removeBlockEntity(pos);
			}
		}


		@Override
		public FluidState getFluidState(BlockState state) {
			return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
		}

		@Override
		protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
			builder.add(BlockStateProperties.WATERLOGGED);
			super.createBlockStateDefinition(builder);
		}

		@Override
		public BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState,
									  World world, BlockPos pos, BlockPos neighbourPos) {
			if (state.getValue(BlockStateProperties.WATERLOGGED))
				world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
			return state;
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext context) {
			FluidState FluidState = context.getLevel().getFluidState(context.getClickedPos());
			return super.getStateForPlacement(context).setValue(BlockStateProperties.WATERLOGGED, Boolean.valueOf(FluidState.getType() == Fluids.WATER));
		}

	}

	public static class MagnetBlock extends RopeBlockBase {

		public MagnetBlock(Properties properties) {
			super(properties);
		}

		@Override
		public VoxelShape getShape(BlockState state, IBlockAccess worldIn, BlockPos pos, CollisionContext context) {
			return AllShapes.PULLEY_MAGNET;
		}

	}

	public static class RopeBlock extends RopeBlockBase {

		public RopeBlock(Properties properties) {
			super(properties);
		}

		@Override
		public VoxelShape getShape(BlockState state, IBlockAccess worldIn, BlockPos pos, CollisionContext context) {
			return AllShapes.FOUR_VOXEL_POLE.get(Direction.UP);
		}
	}

}
