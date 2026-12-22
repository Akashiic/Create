package com.simibubi.create.content.logistics.redstoneRequester;

import java.util.List;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.core.Direction.AxisDirection;
import com.akashic.modern.core.component.DataComponents;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.chat.Component;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.component.CustomData;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import net.minecraft.world.World;
import net.minecraft.world.IBlockAccess;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Rotation;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;

public class RedstoneRequesterBlock extends ModernBlock implements IBE<RedstoneRequesterBlockEntity>, IWrenchable {

	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

	public RedstoneRequesterBlock(Properties pProperties) {
		super(pProperties);
		registerDefaultState(defaultBlockState().setValue(POWERED, false));
	}

	@Override
	protected void createBlockStateDefinition(
		com.akashic.modern.world.level.block.state.StateDefinition.Builder pBuilder) {
		super.createBlockStateDefinition(pBuilder.add(POWERED, AXIS));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext pContext) {
		BlockState stateForPlacement = super.getStateForPlacement(pContext);
		if (stateForPlacement == null)
			return null;
		return stateForPlacement.setValue(AXIS, pContext.getHorizontalDirection()
			.getAxis())
			.setValue(POWERED, pContext.getLevel()
				.hasNeighborSignal(pContext.getClickedPos()));
	}

	@Override
	public boolean shouldCheckWeakPower(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
		return false;
	}

	@Override
	public boolean hasAnalogOutputSignal(BlockState pState) {
		return true;
	}

	@Override
	public int getAnalogOutputSignal(BlockState pBlockState, World pLevel, BlockPos pPos) {
		RedstoneRequesterBlockEntity req = getBlockEntity(pLevel, pPos);
		return req != null && req.lastRequestSucceeded ? 15 : 0;
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, World level, BlockPos pos, EntityPlayer player, BlockHitResult hitResult) {
		return onBlockEntityUse(level, pos, be -> be.use(player));
	}

	public static void programRequester(EntityPlayerMP player, StockTickerBlockEntity be, PackageOrderWithCrafts order, String address) {
		ItemStack stack = player.getMainHandItem();
		boolean isRequester = AllBlocks.REDSTONE_REQUESTER.isIn(stack);
		boolean isShopCloth = AllItemTags.TABLE_CLOTHS.matches(stack);
		if (!isRequester && !isShopCloth)
			return;

		String targetDim = player.level()
			.dimension()
			.location()
			.toString();
		AutoRequestData autoRequestData = new AutoRequestData(order, address, be.getBlockPos(), targetDim, false);

		autoRequestData.writeToItem(BlockPos.ZERO, stack);

		if (isRequester) {
			NBTTagCompound beTag = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
			beTag.putUUID("Freq", be.behaviour.freqId);
			ModernBlockEntity.addEntityType(beTag, AllBlockEntityTypes.REDSTONE_REQUESTER.get());
			stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(beTag));
		}

		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
	}

	public static void appendRequesterTooltip(ItemStack pStack, List<Component> pTooltip) {
		if (!pStack.has(AllDataComponents.AUTO_REQUEST_DATA))
			return;

		AutoRequestData data = pStack.get(AllDataComponents.AUTO_REQUEST_DATA);

		//noinspection DataFlowIssue
		for (BigItemStack entry : data.encodedRequest().stacks()) {
			pTooltip.add(entry.stack.getHoverName()
				.copy()
				.append(" x")
				.append(String.valueOf(entry.count))
				.withStyle(EnumChatFormatting.GRAY));
		}

		CreateLang.translate("logistically_linked.tooltip_clear")
			.style(EnumChatFormatting.DARK_GRAY)
			.addTo(pTooltip);
	}

	@Override
	public void setPlacedBy(World pLevel, BlockPos requesterPos, BlockState pState, EntityLivingBase pPlacer, ItemStack pStack) {
		EntityPlayer player = pPlacer instanceof EntityPlayer ? (EntityPlayer) pPlacer : null;
		withBlockEntityDo(pLevel, requesterPos, rrbe -> {
			AutoRequestData data = AutoRequestData.readFromItem(pLevel, player, requesterPos, pStack);
			if (data == null)
				return;
			rrbe.encodedRequest = data.encodedRequest();
			rrbe.encodedTargetAdress = data.encodedTargetAddress();
		});
	}

	@Override
	public void neighborChanged(BlockState pState, World pLevel, BlockPos pPos, Block pNeighborBlock,
		BlockPos pNeighborPos, boolean pMovedByPiston) {
		if (pLevel.isRemote)
			return;
		pLevel.setBlockAndUpdate(pPos, pState.setValue(POWERED, pLevel.hasNeighborSignal(pPos)));
		withBlockEntityDo(pLevel, pPos, RedstoneRequesterBlockEntity::onRedstonePowerChanged);
	}

	@Override
	public Class<RedstoneRequesterBlockEntity> getBlockEntityClass() {
		return RedstoneRequesterBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends RedstoneRequesterBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.REDSTONE_REQUESTER.get();
	}

	@Override
	public boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
		return false;
	}

	@Override
	public BlockState rotate(BlockState pState, Rotation pRotation) {
		return pState.setValue(AXIS, pRotation.rotate(Direction.get(AxisDirection.POSITIVE, pState.getValue(AXIS)))
			.getAxis());
	}

}
