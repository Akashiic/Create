package com.simibubi.create.content.trains.track;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.trains.track.TrackPlacement.PlacementInfo;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.data.Pair;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction.AxisDirection;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.InteractionResultHolder;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.BlockItem;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.SoundType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent;
import com.akashic.modern.world.item.ItemProperties;

@EventBusSubscriber(Side.CLIENT)
public class TrackBlockItem extends BlockItem {

	public TrackBlockItem(Block pBlock, ItemProperties pProperties) {
		super(pBlock, pProperties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand usedHand) {
		ItemStack stack = player.getItemInHand(usedHand);
		if (player.isShiftKeyDown() && isFoil(stack)) {
			return clearSelection(stack, level, player);
		} else {
			return super.use(level, player, usedHand);
		}
	}

	@Override
	public InteractionResult useOn(UseOnContext pContext) {
		ItemStack stack = pContext.getItemInHand();
		BlockPos pos = pContext.getClickedPos();
		World level = pContext.getLevel();
		BlockState state = level.getBlockState(pos);
		EntityPlayer player = pContext.getPlayer();

		if (player == null)
			return super.useOn(pContext);
		if (pContext.getHand() == InteractionHand.OFF_HAND)
			return super.useOn(pContext);

		Vec3 lookAngle = player.getLookAngle();

		if (!isFoil(stack)) {
			if (state.getBlock() instanceof TrackBlock track && track.getTrackAxes(level, pos, state)
				.size() > 1) {
				if (!level.isRemote)
					player.displayClientMessage(CreateLang.translateDirect("track.junction_start")
						.withStyle(EnumChatFormatting.RED), true);
				return InteractionResult.SUCCESS;
			}

			if (level.getBlockEntity(pos) instanceof TrackBlockEntity tbe && tbe.isTilted()) {
				if (!level.isRemote)
					player.displayClientMessage(CreateLang.translateDirect("track.turn_start")
						.withStyle(EnumChatFormatting.RED), true);
				return InteractionResult.SUCCESS;
			}

			if (select(level, pos, lookAngle, stack)) {
				level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.75f, 1);
				return InteractionResult.SUCCESS;
			}
			return super.useOn(pContext);
		} else if (player.isShiftKeyDown()) {
			return clearSelection(stack, level, player).getResult();
		}

		boolean placing = !(state.getBlock() instanceof ITrackBlock);
		boolean extend = stack.getOrDefault(AllDataComponents.TRACK_EXTENDED_CURVE, false);
		stack.remove(AllDataComponents.TRACK_EXTENDED_CURVE);

		if (placing) {
			if (!state.canBeReplaced())
				pos = pos.relative(pContext.getClickedFace());
			state = getPlacementState(pContext);
			if (state == null)
				return InteractionResult.FAIL;
		}

		ItemStack offhandItem = player.getOffhandItem();
		boolean hasGirder = AllBlocks.METAL_GIRDER.isIn(offhandItem);
		PlacementInfo info = TrackPlacement.tryConnect(level, player, pos, state, stack, hasGirder, extend);

		if (info.message != null && !level.isRemote)
			player.displayClientMessage(CreateLang.translateDirect(info.message), true);
		if (!info.valid) {
			AllSoundEvents.DENY.playFrom(player, 1, 1);
			return InteractionResult.FAIL;
		}

		if (level.isRemote)
			return InteractionResult.SUCCESS;

		stack = player.getMainHandItem();
		if (AllTags.AllBlockTags.TRACKS.matches(stack)) {
			stack.remove(AllDataComponents.TRACK_CONNECTING_FROM);
			stack.remove(AllDataComponents.TRACK_EXTENDED_CURVE);
			player.setItemInHand(pContext.getHand(), stack);
		}

		com.akashic.modern.world.level.block.SoundType soundtype = state.getSoundType();
		if (soundtype != null)
			level.playSound(null, pos, soundtype.getPlaceSound(), SoundSource.BLOCKS,
				(soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);

		return InteractionResult.SUCCESS;
	}

	public static InteractionResultHolder<ItemStack> clearSelection(ItemStack stack, World level, EntityPlayer player) {
		if (level.isRemote) {
			level.playSound(player, player.blockPosition(), SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.75f, 1.0f);
		} else {
			player.displayClientMessage(CreateLang.translateDirect("track.selection_cleared"), true);
			stack.remove(AllDataComponents.TRACK_CONNECTING_FROM);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isRemote);
	}

	public BlockState getPlacementState(UseOnContext pContext) {
		return getPlacementState(updatePlacementContext(new BlockPlaceContext(pContext)));
	}

	public static boolean select(World world, BlockPos pos, Vec3 lookVec, ItemStack heldItem) {
		BlockState blockState = world.getBlockState(pos);
		Block block = blockState.getBlock();
		if (!(block instanceof ITrackBlock track))
			return false;

		Pair<Vec3, AxisDirection> nearestTrackAxis = track.getNearestTrackAxis(world, pos, blockState, lookVec);
		Vec3 axis = nearestTrackAxis.getFirst()
			.scale(nearestTrackAxis.getSecond() == AxisDirection.POSITIVE ? -1 : 1);
		Vec3 end = track.getCurveStart(world, pos, blockState, axis);
		Vec3 normal = track.getUpNormal(world, pos, blockState)
			.normalize();

		heldItem.set(AllDataComponents.TRACK_CONNECTING_FROM, new TrackPlacement.ConnectingFrom(pos, axis, normal, end));
		return true;
	}

	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void sendExtenderPacket(PlayerInteractEvent.RightClickBlock event) {
		ItemStack stack = event.getItemStack();
		if (!event.getLevel().isRemote)
			return;
		if (!AllTags.AllBlockTags.TRACKS.matches(stack))
			return;
		if (Minecraft.getMinecraft().gameSettings.keyBindSprint.isDown())
			CatnipServices.NETWORK.sendToServer(new PlaceExtendedCurvePacket(event.getHand() == InteractionHand.MAIN_HAND, true));
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return stack.has(AllDataComponents.TRACK_CONNECTING_FROM);
	}

}
