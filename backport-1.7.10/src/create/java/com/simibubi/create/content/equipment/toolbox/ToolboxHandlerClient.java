package com.simibubi.create.content.equipment.toolbox;

import static com.simibubi.create.foundation.gui.AllGuiTextures.TOOLBELT_HOTBAR_OFF;
import static com.simibubi.create.foundation.gui.AllGuiTextures.TOOLBELT_HOTBAR_ON;
import static com.simibubi.create.foundation.gui.AllGuiTextures.TOOLBELT_SELECTED_OFF;
import static com.simibubi.create.foundation.gui.AllGuiTextures.TOOLBELT_SELECTED_ON;

import java.util.Comparator;
import java.util.List;

import com.google.common.collect.ImmutableList;
import com.akashic.modern.blaze3d.systems.RenderSystem;
import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllKeys;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.nbt.NBTHelper;
import net.createmod.catnip.platform.CatnipServices;
import com.akashic.modern.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.LayeredDraw;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.level.GameType;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.item.ItemStacks;

public class ToolboxHandlerClient {

	public static final LayeredDraw.Layer OVERLAY = ToolboxHandlerClient::renderOverlay;

	static int COOLDOWN = 0;

	public static void clientTick() {
		if (COOLDOWN > 0 && !AllKeys.TOOLBELT.isPressed())
			COOLDOWN--;
	}

	public static boolean onPickItem() {
		Minecraft mc = Minecraft.getMinecraft();
		EntityClientPlayerMP player = mc.thePlayer;
		if (player == null)
			return false;
		World level = player.level();
		HitResult hitResult = mc.getHitResult();

		if (hitResult == null || hitResult.getType() == HitResult.Type.MISS)
			return false;
		if (player.isCreative())
			return false;

		ItemStack result = ItemStacks.EMPTY;
		List<ToolboxBlockEntity> toolboxes = ToolboxHandler.getNearest(player.level(), player, 8);

		if (toolboxes.isEmpty())
			return false;

		if (hitResult.getType() == HitResult.Type.BLOCK) {
			BlockPos pos = ((BlockHitResult) hitResult).getBlockPos();
			BlockState state = level.getBlockState(pos);
			if (state.isAir())
				return false;
			result = state.getCloneItemStack(hitResult, level, pos, player);

		} else if (hitResult.getType() == HitResult.Type.ENTITY) {
			Entity entity = ((EntityHitResult) hitResult).getEntity();
			result = entity.getPickedResult(((EntityHitResult) hitResult).toLegacy());
		}

		if (result.isEmpty())
			return false;

		for (ToolboxBlockEntity toolboxBlockEntity : toolboxes) {
			ToolboxInventory inventory = toolboxBlockEntity.inventory;
			for (int comp = 0; comp < 8; comp++) {
				ItemStack inSlot = inventory.takeFromCompartment(1, comp, true);
				if (inSlot.isEmpty())
					continue;
				if (inSlot.getItem() != result.getItem())
					continue;
				if (!ItemStacks.matches(inSlot, result))
					continue;

				CatnipServices.NETWORK.sendToServer(
					new ToolboxEquipPacket(toolboxBlockEntity.getBlockPos(), comp, player.getInventory().currentItem));
				return true;
			}

		}

		return false;
	}

	public static void onKeyInput(int key, boolean pressed) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.playerController == null || mc.playerController.getPlayerMode() == GameType.SPECTATOR)
			return;

		if (!AllKeys.TOOLBELT.doesModifierAndCodeMatch(key))
			return;
		if (COOLDOWN > 0)
			return;
		EntityClientPlayerMP player = mc.thePlayer;
		if (player == null)
			return;
		World level = player.level();

		List<ToolboxBlockEntity> toolboxes = ToolboxHandler.getNearest(player.level(), player, 8);
		toolboxes.sort(Comparator.comparing(ToolboxBlockEntity::getUniqueId));

		NBTTagCompound compound = player.getPersistentData()
			.getCompound("CreateToolboxData");

		String slotKey = String.valueOf(player.getInventory().currentItem);
		boolean equipped = compound.contains(slotKey);

		if (equipped) {
			BlockPos pos = NBTHelper.readBlockPos(compound.getCompound(slotKey), "Pos");
			double max = ToolboxHandler.getMaxRange(player);
			boolean canReachToolbox = ToolboxHandler.distance(player.position(), pos) < max * max;

			if (canReachToolbox) {
				TileEntity blockEntity = level.getBlockEntity(pos);
				if (blockEntity instanceof ToolboxBlockEntity) {
					RadialToolboxMenu screen = new RadialToolboxMenu(toolboxes,
						RadialToolboxMenu.State.SELECT_ITEM_UNEQUIP, (ToolboxBlockEntity) blockEntity);
					screen.prevSlot(compound.getCompound(slotKey)
						.getInt("Slot"));
					ScreenOpener.open(screen);
					return;
				}
			}

			ScreenOpener.open(new RadialToolboxMenu(ImmutableList.of(), RadialToolboxMenu.State.DETACH, null));
			return;
		}

		if (toolboxes.isEmpty())
			return;

		if (toolboxes.size() == 1)
			ScreenOpener.open(new RadialToolboxMenu(toolboxes, RadialToolboxMenu.State.SELECT_ITEM, toolboxes.get(0)));
		else
			ScreenOpener.open(new RadialToolboxMenu(toolboxes, RadialToolboxMenu.State.SELECT_BOX, null));
	}

	public static void renderOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
		int width = guiGraphics.guiWidth();
		int height = guiGraphics.guiHeight();
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.gameSettings.hideGUI || mc.playerController.getPlayerMode() == GameType.SPECTATOR)
			return;

		int x = width / 2 - 90;
		int y = height - 23;
		RenderSystem.enableDepthTest();

		EntityPlayer player = mc.thePlayer;
		NBTTagCompound persistentData = player.getPersistentData();
		if (!persistentData.contains("CreateToolboxData"))
			return;

		NBTTagCompound compound = player.getPersistentData()
			.getCompound("CreateToolboxData");

		if (compound.isEmpty())
			return;

		PoseStack poseStack = guiGraphics.pose();
		poseStack.pushPose();
		for (int slot = 0; slot < 9; slot++) {
			String key = String.valueOf(slot);
			if (!compound.contains(key))
				continue;
			BlockPos pos = NBTHelper.readBlockPos(compound.getCompound(key), "Pos");
			double max = ToolboxHandler.getMaxRange(player);
			boolean selected = player.getInventory().currentItem == slot;
			int offset = selected ? 1 : 0;
			AllGuiTextures texture = ToolboxHandler.distance(player.position(), pos) < max * max
				? selected ? TOOLBELT_SELECTED_ON : TOOLBELT_HOTBAR_ON
				: selected ? TOOLBELT_SELECTED_OFF : TOOLBELT_HOTBAR_OFF;
			texture.render(guiGraphics, x + 20 * slot - offset, y + offset);
		}
		poseStack.popPose();
	}

}
