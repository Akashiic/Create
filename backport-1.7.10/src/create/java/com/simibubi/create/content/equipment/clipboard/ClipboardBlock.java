package com.simibubi.create.content.equipment.clipboard;

import java.util.List;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.api.schematic.requirement.SpecialBlockItemRequirement;

import com.simibubi.create.content.schematics.requirement.ItemRequirement;

import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;

import com.simibubi.create.content.schematics.requirement.ItemRequirement.PartialStrictNbtStackRequirement;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;

import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import com.akashic.modern.world.level.block.ShulkerBoxBlock;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition.Builder;
import com.akashic.modern.world.level.block.state.properties.AttachFace;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.storage.loot.LootParams;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.VoxelShape;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforge.common.util.FakePlayer;

import javax.annotation.Nullable;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.block.BlockLogic;

public class ClipboardBlock extends FaceAttachedHorizontalDirectionalBlock
	implements IBE<ClipboardBlockEntity>, IWrenchable, ProperWaterloggedBlock, SpecialBlockItemRequirement {

	public static final BooleanProperty WRITTEN = BooleanProperty.create("written");


	public ClipboardBlock(Properties pProperties) {
		super(pProperties);
		registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false)
			.setValue(WRITTEN, false));
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
		super.createBlockStateDefinition(pBuilder.add(WRITTEN, FACE, FACING, WATERLOGGED));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext pContext) {
		BlockState stateForPlacement = super.getStateForPlacement(pContext);
		if (stateForPlacement == null)
			return null;
		if (stateForPlacement.getValue(FACE) != AttachFace.WALL)
			stateForPlacement = stateForPlacement.setValue(FACING, stateForPlacement.getValue(FACING)
				.getOpposite());
		return withWater(stateForPlacement, pContext).setValue(WRITTEN, !pContext.getItemInHand().isComponentsPatchEmpty());
	}

	@Override
	public VoxelShape getShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos, CollisionContext pContext) {
		return (switch (pState.getValue(FACE)) {
		case FLOOR -> AllShapes.CLIPBOARD_FLOOR;
		case CEILING -> AllShapes.CLIPBOARD_CEILING;
		default -> AllShapes.CLIPBOARD_WALL;
		}).get(pState.getValue(FACING));
	}

	public boolean canSurvive(BlockState pState, World pLevel, BlockPos pPos) {
		return !pLevel.getBlockState(pPos.relative(getConnectedDirection(pState).getOpposite()))
			.canBeReplaced();
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, World level, BlockPos pos, EntityPlayer player, BlockHitResult hitResult) {
		if (player.isShiftKeyDown()) {
			breakAndCollect(state, level, pos, player);
			return InteractionResult.SUCCESS;
		}

		return onBlockEntityUse(level, pos, cbe -> {
			if (level.isRemote)
				CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> openScreen(player, cbe.components(), pos));
			return InteractionResult.SUCCESS;
		});
	}

	@SideOnly(Side.CLIENT)
	private void openScreen(EntityPlayer player, DataComponentMap components, BlockPos pos) {
		if (Minecraft.getMinecraft().thePlayer == player)
			ScreenOpener.open(new ClipboardScreen(player.getInventory().selected, components, pos));
	}

	@Override
	public void attack(BlockState pState, World pLevel, BlockPos pPos, EntityPlayer pPlayer) {
		breakAndCollect(pState, pLevel, pPos, pPlayer);
	}

	private void breakAndCollect(BlockState pState, World pLevel, BlockPos pPos, EntityPlayer pPlayer) {
		if (pPlayer instanceof FakePlayer)
			return;
		if (pLevel.isRemote)
			return;
		ItemStack cloneItemStack = getCloneItemStack(pLevel, pPos, pState);
		pLevel.destroyBlock(pPos, false);
		if (pLevel.getBlockState(pPos) != pState) {
			InventoryPlayer inv = pPlayer.getInventory();
			ItemStack selected = inv.getSelected();
			if (selected.isEmpty()) {
				inv.setItem(inv.selected, cloneItemStack);
			} else {
				inv.placeItemBackInInventory(cloneItemStack);
			}
		}
	}

	@Override
	public ItemStack getCloneItemStack(World level, BlockPos pos, BlockState state) {
		return applyComponentsToDropStack(ItemStacks.of(this), level.getBlockEntity(pos));
	}

	@Override
	public BlockState playerWillDestroy(World level, BlockPos pos, BlockState state, EntityPlayer player) {
		if (!(level.getBlockEntity(pos) instanceof ClipboardBlockEntity cbe))
			return state;
		if (level.isRemote || player.isCreative())
			return state;
		BlockLogic.popResource(level, pos, applyComponentsToDropStack(ItemStacks.of(this), cbe));

		return state;
	}

	@Override
	public List<ItemStack> getDrops(BlockState pState, LootParams.Builder pBuilder) {
		if (!(pBuilder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof ClipboardBlockEntity cbe))
			return super.getDrops(pState, pBuilder);
		ItemStack drop = applyComponentsToDropStack(ItemStacks.of(this), cbe);
		pBuilder.withDynamicDrop(ShulkerBoxBlock.CONTENTS, c -> c.accept(drop.copy()));
		return ImmutableList.of(drop);
	}

	@SuppressWarnings("deprecation")
	private ItemStack applyComponentsToDropStack(ItemStack stack, TileEntity blockEntity) {
		if (blockEntity instanceof ClipboardBlockEntity cbe) {
			stack.applyComponents(cbe.components());
			return stack;
		}
		return stack;
	}

	@Override
	public FluidState getFluidState(BlockState pState) {
		return fluidState(pState);
	}

	@Override
	public BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState, World pLevel,
		BlockPos pCurrentPos, BlockPos pFacingPos) {
		updateWater(pLevel, pState, pCurrentPos);
		return super.updateShape(pState, pFacing, pFacingState, pLevel, pCurrentPos, pFacingPos);
	}

	@Override
	public Class<ClipboardBlockEntity> getBlockEntityClass() {
		return ClipboardBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends ClipboardBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.CLIPBOARD.get();
	}


	@Override
	public ItemRequirement getRequiredItems(BlockState state, @Nullable TileEntity blockEntity) {
		ItemStack clipboardStack = ItemStacks.of(AllBlocks.CLIPBOARD.asItem());
		if (blockEntity instanceof ClipboardBlockEntity clipboard) {
			clipboardStack.applyComponents(clipboard.components());
		}
		return new ItemRequirement(List.of(new PartialStrictNbtStackRequirement(clipboardStack, ItemUseType.CONSUME,
			List.of(AllDataComponents.CLIPBOARD_CONTENT))));
	}
}
