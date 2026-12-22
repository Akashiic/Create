package com.simibubi.create.content.trains.schedule;

import java.util.List;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.schedule.destination.DestinationInstruction;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.recipe.ItemCopyingRecipe.SupportsItemCopying;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.data.Couple;
import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.InteractionResultHolder;
import com.akashic.modern.world.MenuProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.TooltipFlag;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.ModernItem;

public class ScheduleItem extends ModernItem implements MenuProvider, SupportsItemCopying {

	public ScheduleItem(ItemProperties pProperties) {
		super(pProperties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() == null)
			return InteractionResult.PASS;
		return use(context.getLevel(), context.getPlayer(), context.getHand()).getResult();
	}

	@Override
	public InteractionResultHolder<ItemStack> use(World world, EntityPlayer player, InteractionHand hand) {
		ItemStack heldItem = player.getItemInHand(hand);

		if (!player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND) {
			if (!world.isRemote && player instanceof EntityPlayerMP)
				player.openMenu(this, buf -> {
					ItemStack.STREAM_CODEC.encode(buf, heldItem);
				});
			return InteractionResultHolder.success(heldItem);
		}
		return InteractionResultHolder.pass(heldItem);
	}

	public InteractionResult handScheduleTo(ItemStack pStack, EntityPlayer pPlayer, EntityLivingBase pInteractionTarget,
											InteractionHand pUsedHand) {
		InteractionResult pass = InteractionResult.PASS;

		Schedule schedule = getSchedule(pStack);
		if (schedule == null)
			return pass;
		if (pInteractionTarget == null)
			return pass;
		Entity rootVehicle = pInteractionTarget.getRootVehicle();
		if (!(rootVehicle instanceof CarriageContraptionEntity entity))
			return pass;
		if (pPlayer.level().isRemote)
			return InteractionResult.SUCCESS;

		Contraption contraption = entity.getContraption();
		if (contraption instanceof CarriageContraption cc) {

			Train train = entity.getCarriage().train;
			if (train == null)
				return InteractionResult.SUCCESS;

			Integer seatIndex = contraption.getSeatMapping()
				.get(pInteractionTarget.getUUID());
			if (seatIndex == null)
				return InteractionResult.SUCCESS;
			BlockPos seatPos = contraption.getSeats()
				.get(seatIndex);
			Couple<Boolean> directions = cc.conductorSeats.get(seatPos);
			if (directions == null) {
				pPlayer.displayClientMessage(CreateLang.translateDirect("schedule.non_controlling_seat"), true);
				AllSoundEvents.DENY.playOnServer(pPlayer.level(), pPlayer.blockPosition(), 1, 1);
				return InteractionResult.SUCCESS;
			}

			if (train.runtime.getSchedule() != null) {
				AllSoundEvents.DENY.playOnServer(pPlayer.level(), pPlayer.blockPosition(), 1, 1);
				pPlayer.displayClientMessage(CreateLang.translateDirect("schedule.remove_with_empty_hand"), true);
				return InteractionResult.SUCCESS;
			}

			if (schedule.entries.isEmpty()) {
				AllSoundEvents.DENY.playOnServer(pPlayer.level(), pPlayer.blockPosition(), 1, 1);
				pPlayer.displayClientMessage(CreateLang.translateDirect("schedule.no_stops"), true);
				return InteractionResult.SUCCESS;
			}

			train.runtime.setSchedule(schedule, false);
			AllAdvancements.CONDUCTOR.awardTo(pPlayer);
			AllSoundEvents.CONFIRM.playOnServer(pPlayer.level(), pPlayer.blockPosition(), 1, 1);
			pPlayer.displayClientMessage(CreateLang.translateDirect("schedule.applied_to_train")
				.withStyle(EnumChatFormatting.GREEN), true);
			pStack.shrink(1);
			pPlayer.setItemInHand(pUsedHand, pStack.isEmpty() ? ItemStacks.EMPTY : pStack);
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
		Schedule schedule = getSchedule(context.registries(), stack);
		if (schedule == null || schedule.entries.isEmpty())
			return;

		MutableComponent caret = Component.literal("> ").withStyle(EnumChatFormatting.GRAY);
		MutableComponent arrow = Component.literal("-> ").withStyle(EnumChatFormatting.GRAY);

		List<ScheduleEntry> entries = schedule.entries;
		for (int i = 0; i < entries.size(); i++) {
			boolean current = i == schedule.savedProgress && schedule.entries.size() > 1;
			ScheduleEntry entry = entries.get(i);
			if (!(entry.instruction instanceof DestinationInstruction destination))
				continue;
			EnumChatFormatting format = current ? EnumChatFormatting.YELLOW : EnumChatFormatting.GOLD;
			MutableComponent prefix = current ? arrow : caret;
			tooltip.add(prefix.copy()
				.append(Component.literal(destination.getFilter()).withStyle(format)));
		}
	}

	public static Schedule getSchedule(ItemStack pStack) {
		if (!pStack.has(AllDataComponents.TRAIN_SCHEDULE))
			return null;
		return Schedule.fromTag(pStack.get(AllDataComponents.TRAIN_SCHEDULE));
	}

	@Override
	public Container createMenu(int id, InventoryPlayer inv, EntityPlayer player) {
		ItemStack heldItem = player.getMainHandItem();
		return new ScheduleMenu(AllMenuTypes.SCHEDULE.get(), id, inv, heldItem);
	}

	@Override
	public Component getDisplayName() {
		return getDescription();
	}

	@Override
	public DataComponentType<?> getComponentType() {
		return AllDataComponents.TRAIN_SCHEDULE;
	}

}
