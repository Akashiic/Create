package com.simibubi.create.content.logistics.filter;

import java.util.Collections;
import java.util.List;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.filter.FilterItemStack.PackageFilterItemStack;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.network.chat.Component;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.ItemProperties;

public class PackageFilterItem extends FilterItem {
	protected PackageFilterItem(ItemProperties properties) {
		super(properties);
	}

	@Override
	public List<Component> makeSummary(ItemStack filter) {
		String address = PackageItem.getAddress(filter);
		if (address.isBlank())
			return Collections.emptyList();

		return List.of(CreateLang.text("-> ")
			.style(EnumChatFormatting.GRAY)
			.add(CreateLang.text(address)
				.style(EnumChatFormatting.GOLD))
			.component());
	}

	@Override
	public Container createMenu(int id, InventoryPlayer inv, EntityPlayer player) {
		return PackageFilterMenu.create(id, inv, player.getMainHandItem());
	}

	@Override
	public List<DataComponentType<?>> getComponentTypes() {
		return List.of(AllDataComponents.PACKAGE_ADDRESS);
	}

	@Override
	public DataComponentType<?> getComponentType() {
		return AllDataComponents.PACKAGE_ADDRESS;
	}

	@Override
	public FilterItemStack makeStackWrapper(ItemStack filter) {
		return new PackageFilterItemStack(filter);
	}

	@Override
	public ItemStack[] getFilterItems(ItemStack stack) {
		return new ItemStack[0];
	}
}
