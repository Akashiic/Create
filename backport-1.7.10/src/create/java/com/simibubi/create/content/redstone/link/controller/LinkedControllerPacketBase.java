package com.simibubi.create.content.redstone.link.controller;

import javax.annotation.Nullable;

import com.simibubi.create.AllItems;
import net.createmod.catnip.net.base.ServerboundPacketPayload;

import com.akashic.modern.core.BlockPos;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;


public abstract class LinkedControllerPacketBase implements ServerboundPacketPayload {
	@Nullable
	private final BlockPos lecternPos;

	public LinkedControllerPacketBase(@Nullable BlockPos lecternPos) {
		this.lecternPos = lecternPos;
	}

	@Nullable
	public BlockPos getLecternPos() {
		return lecternPos;
	}

	@Override
	public void handle(EntityPlayerMP player) {
		if (this.lecternPos != null) {
			TileEntity be = player.level().getBlockEntity(lecternPos);
			if (!(be instanceof LecternControllerBlockEntity))
				return;
			handleLectern(player, (LecternControllerBlockEntity) be);
		} else {
			ItemStack controller = player.getMainHandItem();
			if (!AllItems.LINKED_CONTROLLER.isIn(controller)) {
				controller = player.getOffhandItem();
				if (!AllItems.LINKED_CONTROLLER.isIn(controller))
					return;
			}
			handleItem(player, controller);
		}
	}

	protected abstract void handleItem(EntityPlayerMP player, ItemStack heldItem);
	protected abstract void handleLectern(EntityPlayerMP player, LecternControllerBlockEntity lectern);
}
