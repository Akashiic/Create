package com.simibubi.create.content.redstone.link.controller;

import java.util.function.Consumer;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler.Frequency;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;

import net.createmod.catnip.data.Couple;
import net.createmod.catnip.platform.CatnipServices;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.chat.Component;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.InteractionResultHolder;
import com.akashic.modern.world.MenuProvider;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.component.ItemContainerContents;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.LecternBlock;
import com.akashic.modern.world.level.block.state.BlockState;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforge.client.extensions.common.IClientItemExtensions;
import com.akashic.modern.neoforge.items.ItemStackHandler;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;

public class LinkedControllerItem extends ModernItem implements MenuProvider {

	public LinkedControllerItem(ItemProperties properties) {
		super(properties);
	}

	@Override
	public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
		EntityPlayer player = ctx.getPlayer();
		if (player == null)
			return InteractionResult.PASS;
		World world = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		BlockState hitState = world.getBlockState(pos);

		if (player.mayBuild()) {
			if (player.isShiftKeyDown()) {
				if (AllBlocks.LECTERN_CONTROLLER.has(hitState)) {
					if (!world.isRemote)
						AllBlocks.LECTERN_CONTROLLER.get().withBlockEntityDo(world, pos, be ->
							be.swapControllers(stack, player, ctx.getHand(), hitState));
					return InteractionResult.SUCCESS;
				}
			} else {
				if (AllBlocks.REDSTONE_LINK.has(hitState)) {
					if (world.isRemote)
						CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> this.toggleBindMode(ctx.getClickedPos()));
					player.getCooldowns()
						.addCooldown(this, 2);
					return InteractionResult.SUCCESS;
				}

				if (hitState.is(Blocks.LECTERN) && !hitState.getValue(LecternBlock.HAS_BOOK)) {
					if (!world.isRemote) {
						ItemStack lecternStack = player.isCreative() ? stack.copy() : stack.split(1);
						AllBlocks.LECTERN_CONTROLLER.get().replaceLectern(hitState, world, pos, lecternStack);
					}
					return InteractionResult.SUCCESS;
				}

				if (AllBlocks.LECTERN_CONTROLLER.has(hitState))
					return InteractionResult.PASS;
			}
		}

		return use(world, player, ctx.getHand()).getResult();
	}

	@Override
	public InteractionResultHolder<ItemStack> use(World world, EntityPlayer player, InteractionHand hand) {
		ItemStack heldItem = player.getItemInHand(hand);

		if (player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND) {
			if (!world.isRemote && player instanceof EntityPlayerMP && player.mayBuild())
				player.openMenu(this, buf -> {
					ItemStack.STREAM_CODEC.encode(buf, heldItem);
				});
			return InteractionResultHolder.success(heldItem);
		}

		if (!player.isShiftKeyDown()) {
			if (world.isRemote)
				CatnipServices.PLATFORM.executeOnClientOnly(() -> this::toggleActive);
			player.getCooldowns()
				.addCooldown(this, 2);
		}

		return InteractionResultHolder.pass(heldItem);
	}

	@SideOnly(Side.CLIENT)
	private void toggleBindMode(BlockPos pos) {
		LinkedControllerClientHandler.toggleBindMode(pos);
	}

	@SideOnly(Side.CLIENT)
	private void toggleActive() {
		LinkedControllerClientHandler.toggle();
	}

	public static ItemStackHandler getFrequencyItems(ItemStack stack) {
		ItemStackHandler newInv = new ItemStackHandler(12);
		if (AllItems.LINKED_CONTROLLER.get() != stack.getItem())
			throw new IllegalArgumentException("Cannot get frequency items from non-controller: " + stack);
		if (!stack.has(AllDataComponents.LINKED_CONTROLLER_ITEMS))
			return newInv;
		ItemHelper.fillItemStackHandler(stack.getOrDefault(AllDataComponents.LINKED_CONTROLLER_ITEMS, ItemContainerContents.EMPTY), newInv);
		return newInv;
	}

	public static Couple<RedstoneLinkNetworkHandler.Frequency> toFrequency(ItemStack controller, int slot) {
		ItemStackHandler frequencyItems = getFrequencyItems(controller);
		return Couple.create(Frequency.of(frequencyItems.getStackInSlot(slot * 2)),
			Frequency.of(frequencyItems.getStackInSlot(slot * 2 + 1)));
	}

	@Override
	public Container createMenu(int id, InventoryPlayer inv, EntityPlayer player) {
		ItemStack heldItem = player.getMainHandItem();
		return LinkedControllerMenu.create(id, inv, heldItem);
	}

	@Override
	public Component getDisplayName() {
		return getDescription();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		consumer.accept(SimpleCustomRenderer.create(this, new LinkedControllerItemRenderer()));
	}
}
