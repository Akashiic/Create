package com.simibubi.create.content.logistics;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.google.common.cache.Cache;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockEntity;
import com.simibubi.create.content.equipment.clipboard.ClipboardEntry;
import com.simibubi.create.content.trains.schedule.DestinationSuggestions;
import com.simibubi.create.foundation.utility.TickBasedCache;

import net.createmod.catnip.data.IntAttached;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.gui.components.EditBox;
import net.minecraft.client.gui.GuiScreen;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.component.DataComponentMap;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.Vec3;

public class AddressEditBoxHelper {

	private static final Cache<BlockPos, WeakReference<ClipboardBlockEntity>> NEARBY_CLIPBOARDS = new TickBasedCache<>(20, false);

	public static void advertiseClipboard(ClipboardBlockEntity blockEntity) {
		Minecraft mc = Minecraft.getMinecraft();
		EntityPlayer player = mc.thePlayer;
		if (player == null)
			return;
		BlockPos blockPos = blockEntity.getBlockPos();
		if (player.distanceToSqr(Vec3.atCenterOf(blockPos)) > 32 * 32)
			return;
		NEARBY_CLIPBOARDS.put(blockPos, new WeakReference<>(blockEntity));
	}

	public static DestinationSuggestions createSuggestions(GuiScreen screen, EditBox pInput, boolean anchorToBottom, String localAddress) {
		Minecraft mc = Minecraft.getMinecraft();
		EntityPlayer player = mc.thePlayer;
		List<IntAttached<String>> options = new ArrayList<>();
		Set<String> alreadyAdded = new HashSet<>();

		DestinationSuggestions destinationSuggestions = new DestinationSuggestions(mc, screen, pInput, mc.fontRenderer, options,
			anchorToBottom, -72 + pInput.getY() + (anchorToBottom ? 0 : pInput.getHeight()));

		if (player == null)
			return destinationSuggestions;

		if (localAddress != null) {
			options.add(IntAttached.with(-1, localAddress));
			alreadyAdded.add(localAddress);
		}

		for (int i = 0; i < InventoryPlayer.INVENTORY_SIZE; i++)
			appendAddresses(options, alreadyAdded, player.getInventory().getItem(i));

		for (WeakReference<ClipboardBlockEntity> wr : NEARBY_CLIPBOARDS.asMap()
			.values()) {
			ClipboardBlockEntity cbe = wr.get();
			if (cbe != null)
				appendAddresses(options, alreadyAdded, cbe.components());
		}

		return destinationSuggestions;
	}

	private static void appendAddresses(List<IntAttached<String>> options, Set<String> alreadyAdded, ItemStack item) {
		if (item == null || !AllBlocks.CLIPBOARD.isIn(item))
			return;

		appendAddresses(options, alreadyAdded, item.getComponents());
	}

	private static void appendAddresses(List<IntAttached<String>> options, Set<String> alreadyAdded, DataComponentMap components) {
		List<List<ClipboardEntry>> pages = ClipboardEntry.readAll(components);
		pages.forEach(page -> page.forEach(entry -> {
			String string = entry.text.getString();
			if (entry.checked)
				return;
			if (!string.startsWith("#") || string.length() == 1)
				return;
			String address = string.substring(1);
			if (address.isBlank())
				return;
			String trim = address.trim();
			if (!alreadyAdded.add(trim))
				return;
			options.add(IntAttached.withZero(trim));
		}));
	}

}
