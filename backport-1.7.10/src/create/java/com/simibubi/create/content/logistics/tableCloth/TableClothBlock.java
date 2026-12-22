package com.simibubi.create.content.logistics.tableCloth;

import java.util.List;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllShapes;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.logistics.redstoneRequester.AutoRequestData;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.IHaveBigOutline;

import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.ItemInteractionResult;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.BlockItem;
import com.akashic.modern.world.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition.Builder;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.block.ModernBlock;

public class TableClothBlock extends ModernBlock implements IHaveBigOutline, IWrenchable, IBE<TableClothBlockEntity> {

	public static final BooleanProperty HAS_BE = BooleanProperty.create("entity");

	private static final int placementHelperId = PlacementHelpers.register(new PlacementHelper());

	private DyeColor colour;

	public TableClothBlock(Properties pProperties, DyeColor colour) {
		super(pProperties);
		this.colour = colour;
		registerDefaultState(defaultBlockState().setValue(HAS_BE, false));
	}

	public TableClothBlock(Properties pProperties, String type) {
		super(pProperties);
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
		super.createBlockStateDefinition(pBuilder.add(HAS_BE));
	}

	@Override
	public void setPlacedBy(World pLevel, BlockPos pPos, BlockState pState, EntityLivingBase pPlacer, ItemStack pStack) {
		super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
		if (!(pPlacer instanceof EntityPlayer player))
			return;

		AutoRequestData requestData = AutoRequestData.readFromItem(pLevel, player, pPos, pStack);
		if (requestData == null)
			return;

		pLevel.setBlockAndUpdate(pPos, pState.setValue(HAS_BE, true));
		withBlockEntityDo(pLevel, pPos, dcbe -> {
			dcbe.requestData = requestData;
			dcbe.owner = player.getUUID();
			dcbe.facing = player.getDirection()
				.getOpposite();
			AllAdvancements.TABLE_CLOTH_SHOP.awardTo(player);
		});
	}

	@Override
	public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, World level, BlockPos pos, EntityPlayer player, InteractionHand hand, BlockHitResult hitResult) {
		if (hitResult.getDirection() == Direction.DOWN)
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (level.isRemote)
			return ItemInteractionResult.SUCCESS;

		ItemStack heldItem = player.getItemInHand(hand);
		boolean shiftKeyDown = player.isShiftKeyDown();
		if (!player.mayBuild())
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

		IPlacementHelper placementHelper = PlacementHelpers.get(placementHelperId);
		if (placementHelper.matchesItem(heldItem)) {
			if (shiftKeyDown)
				return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
			placementHelper.getOffset(player, level, state, pos, hitResult)
				.placeInWorld(level, (BlockItem) heldItem.getItem(), player, hand, hitResult);
			return ItemInteractionResult.SUCCESS;
		}

		if ((shiftKeyDown || heldItem.isEmpty()) && !state.getValue(HAS_BE))
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

		if (!level.isRemote && !state.getValue(HAS_BE))
			level.setBlockAndUpdate(pos, state.cycle(HAS_BE));

		return onBlockEntityUseItemOn(level, pos, dcbe -> dcbe.use(player, hitResult));
	}

	@Override
	public List<ItemStack> getDrops(BlockState pState,
		net.minecraft.world.level.storage.loot.LootParams.Builder pParams) {
		List<ItemStack> drops = super.getDrops(pState, pParams);

		if (!(pParams.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TableClothBlockEntity dcbe))
			return drops;
		if (!dcbe.isShop())
			return drops;

		for (ItemStack stack : drops) {
			if (AllItemTags.TABLE_CLOTHS.matches(stack)) {
				ItemStack drop = ItemStacks.of(this);
				dcbe.requestData.writeToItem(dcbe.getBlockPos(), drop);
				return List.of(drop);
			}
		}

		return drops;
	}

	@Override
	public VoxelShape getShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos, CollisionContext pContext) {
		return AllShapes.TABLE_CLOTH;
	}

	@Override
	public VoxelShape getInteractionShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos) {
		return AllShapes.TABLE_CLOTH;
	}

	@Override
	public VoxelShape getOcclusionShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos) {
		return AllShapes.TABLE_CLOTH_OCCLUSION;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos,
		CollisionContext pContext) {
		return AllShapes.TABLE_CLOTH_OCCLUSION;
	}

	@Override
	public boolean canSurvive(BlockState p_152922_, World p_152923_, BlockPos p_152924_) {
		return true;
	}

	@Nullable
	public DyeColor getColor() {
		return colour;
	}

	@Nullable
	@Override
	public TileEntity newBlockEntity(BlockPos pos, BlockState state) {
		return state.getValue(HAS_BE) ? IBE.super.newBlockEntity(pos, state) : null;
	}

	@Override
	public void onRemove(BlockState pState, World pLevel, BlockPos pPos, BlockState pNewState, boolean pMovedByPiston) {
		if (!pNewState.getOptionalValue(HAS_BE)
			.orElse(false))
			pNewState = Blocks.AIR.defaultBlockState();

		IBE.onRemove(pState, pLevel, pPos, pNewState);
	}

	@Override
	public Class<TableClothBlockEntity> getBlockEntityClass() {
		return TableClothBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends TableClothBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.TABLE_CLOTH.get();
	}

	private static class PlacementHelper implements IPlacementHelper {

		@Override
		public Predicate<ItemStack> getItemPredicate() {
			return i -> AllItemTags.TABLE_CLOTHS.matches(i.getItem());
		}

		@Override
		public Predicate<BlockState> getStatePredicate() {
			return s -> s.getBlock() instanceof TableClothBlock;
		}

		@Override
		public PlacementOffset getOffset(EntityPlayer player, World world, BlockState state, BlockPos pos,
			BlockHitResult ray) {
			List<Direction> directions = IPlacementHelper.orderedByDistanceExceptAxis(pos, ray.getLocation(), Axis.Y,
				dir -> world.getBlockState(pos.relative(dir))
					.canBeReplaced());

			if (directions.isEmpty())
				return PlacementOffset.fail();
			else
				return PlacementOffset.success(pos.relative(directions.get(0)), s -> s);
		}
	}
}
