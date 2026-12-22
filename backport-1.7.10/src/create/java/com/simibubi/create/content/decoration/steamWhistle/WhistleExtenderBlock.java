package com.simibubi.create.content.decoration.steamWhistle;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.decoration.steamWhistle.WhistleBlock.WhistleSize;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.createmod.catnip.lang.Lang;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import net.minecraft.world.WorldServer;
import com.akashic.modern.util.StringRepresentable;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.ItemInteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition.Builder;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.world.level.block.ModernBlock;

public class WhistleExtenderBlock extends ModernBlock implements IWrenchable {

	public static final EnumProperty<WhistleExtenderShape> SHAPE =
		EnumProperty.create("shape", WhistleExtenderShape.class);
	public static final EnumProperty<WhistleSize> SIZE = WhistleBlock.SIZE;

	public static enum WhistleExtenderShape implements StringRepresentable {
		SINGLE, DOUBLE, DOUBLE_CONNECTED;

		@Override
		public String getSerializedName() {
			return Lang.asId(name());
		}
	}

	public WhistleExtenderBlock(Properties p_49795_) {
		super(p_49795_);
		registerDefaultState(defaultBlockState().setValue(SHAPE, WhistleExtenderShape.SINGLE)
			.setValue(SIZE, WhistleSize.MEDIUM));
	}

	@Override
	public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
		World world = context.getLevel();
		BlockPos pos = context.getClickedPos();

		if (context.getClickLocation().y < context.getClickedPos()
			.getY() + .5f || state.getValue(SHAPE) == WhistleExtenderShape.SINGLE)
			return IWrenchable.super.onSneakWrenched(state, context);
		if (!(world instanceof WorldServer))
			return InteractionResult.SUCCESS;
		world.setBlock(pos, state.setValue(SHAPE, WhistleExtenderShape.SINGLE), LevelExt.UPDATE_ALL);
		IWrenchable.playRemoveSound(world, pos);
		return InteractionResult.SUCCESS;
	}

	protected UseOnContext relocateContext(UseOnContext context, BlockPos target) {
		return new UseOnContext(context.getPlayer(), context.getHand(),
			new BlockHitResult(context.getClickLocation(), context.getClickedFace(), target, context.isInside()));
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, World level, BlockPos pos, EntityPlayer player, InteractionHand hand, BlockHitResult hitResult) {
		if (player == null || !AllBlocks.STEAM_WHISTLE.isIn(stack))
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		BlockPos findRoot = findRoot(level, pos);
		BlockState blockState = level.getBlockState(findRoot);
		if (blockState.getBlock()instanceof WhistleBlock whistle)
			return whistle.useItemOn(stack, blockState, level, findRoot, player, hand,
				new BlockHitResult(hitResult.getLocation(), hitResult.getDirection(), findRoot, hitResult.isInside()));
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	@Override
	public InteractionResult onWrenched(BlockState state, UseOnContext context) {
		World level = context.getLevel();
		BlockPos findRoot = findRoot(level, context.getClickedPos());
		BlockState blockState = level.getBlockState(findRoot);
		if (blockState.getBlock()instanceof WhistleBlock whistle)
			return whistle.onWrenched(blockState, relocateContext(context, findRoot));
		return IWrenchable.super.onWrenched(state, context);
	}

	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, World level, BlockPos pos, EntityPlayer player) {
		return AllBlocks.STEAM_WHISTLE.asStack();
	}

	public static BlockPos findRoot(World pLevel, BlockPos pPos) {
		BlockPos currentPos = pPos.below();
		while (true) {
			BlockState blockState = pLevel.getBlockState(currentPos);
			if (AllBlocks.STEAM_WHISTLE_EXTENSION.has(blockState)) {
				currentPos = currentPos.below();
				continue;
			}
			return currentPos;
		}
	}

	@Override
	public boolean canSurvive(BlockState pState, World pLevel, BlockPos pPos) {
		BlockState below = pLevel.getBlockState(pPos.below());
		return below.is(this) && below.getValue(SHAPE) != WhistleExtenderShape.SINGLE
			|| AllBlocks.STEAM_WHISTLE.has(below);
	}

	public BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState, World pLevel,
		BlockPos pCurrentPos, BlockPos pFacingPos) {
		if (pFacing.getAxis() != Axis.Y)
			return pState;

		if (pFacing == Direction.UP) {
			boolean connected = pState.getValue(SHAPE) == WhistleExtenderShape.DOUBLE_CONNECTED;
			boolean shouldConnect = pLevel.getBlockState(pCurrentPos.above())
				.is(this);
			if (!connected && shouldConnect)
				return pState.setValue(SHAPE, WhistleExtenderShape.DOUBLE_CONNECTED);
			if (connected && !shouldConnect)
				return pState.setValue(SHAPE, WhistleExtenderShape.DOUBLE);
			return pState;
		}

		return !pState.canSurvive(pLevel, pCurrentPos) ? Blocks.AIR.defaultBlockState()
			: pState.setValue(SIZE, pLevel.getBlockState(pCurrentPos.below())
				.getValue(SIZE));
	}

	@Override
	public void onPlace(BlockState pState, World pLevel, BlockPos pPos, BlockState pOldState, boolean pIsMoving) {
		if (pOldState.getBlock() != this || pOldState.getValue(SHAPE) != pState.getValue(SHAPE))
			WhistleBlock.queuePitchUpdate(pLevel, findRoot(pLevel, pPos));
	}

	@Override
	public void onRemove(BlockState pState, World pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
		if (pNewState.getBlock() != this)
			WhistleBlock.queuePitchUpdate(pLevel, findRoot(pLevel, pPos));
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
		super.createBlockStateDefinition(pBuilder.add(SHAPE, SIZE));
	}

	@Override
	public VoxelShape getShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos, CollisionContext pContext) {
		WhistleSize size = pState.getValue(SIZE);
		switch (pState.getValue(SHAPE)) {
		case DOUBLE:
			return size == WhistleSize.LARGE ? AllShapes.WHISTLE_EXTENDER_LARGE_DOUBLE
				: size == WhistleSize.MEDIUM ? AllShapes.WHISTLE_EXTENDER_MEDIUM_DOUBLE
					: AllShapes.WHISTLE_EXTENDER_SMALL_DOUBLE;
		case DOUBLE_CONNECTED:
			return size == WhistleSize.LARGE ? AllShapes.WHISTLE_EXTENDER_LARGE_DOUBLE_CONNECTED
				: size == WhistleSize.MEDIUM ? AllShapes.WHISTLE_EXTENDER_MEDIUM_DOUBLE_CONNECTED
					: AllShapes.WHISTLE_EXTENDER_SMALL_DOUBLE_CONNECTED;
		case SINGLE:
		default:
			return size == WhistleSize.LARGE ? AllShapes.WHISTLE_EXTENDER_LARGE
				: size == WhistleSize.MEDIUM ? AllShapes.WHISTLE_EXTENDER_MEDIUM : AllShapes.WHISTLE_EXTENDER_SMALL;
		}
	}

	@Override
	public boolean hidesNeighborFace(IBlockAccess level, BlockPos pos, BlockState state, BlockState neighborState,
		Direction dir) {
		return AllBlocks.STEAM_WHISTLE.has(neighborState) && dir == Direction.DOWN;
	}

}
