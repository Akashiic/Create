package com.simibubi.create.content.logistics.filter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.filter.FilterItemStack.AttributeFilterItemStack;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute.ItemAttributeEntry;
import com.simibubi.create.content.logistics.item.filter.attribute.attributes.InTagAttribute;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.tags.TagKey;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ItemStacks;

public class AttributeFilterItem extends FilterItem {
	protected AttributeFilterItem(ItemProperties properties) {
		super(properties);
	}

	@Override
	public List<Component> makeSummary(ItemStack filter) {
		List<Component> list = new ArrayList<>();

		AttributeFilterWhitelistMode whitelistMode = filter.get(AllDataComponents.ATTRIBUTE_FILTER_WHITELIST_MODE);
		list.add((whitelistMode == AttributeFilterWhitelistMode.WHITELIST_CONJ
			? CreateLang.translateDirect("gui.attribute_filter.allow_list_conjunctive")
			: whitelistMode == AttributeFilterWhitelistMode.WHITELIST_DISJ
			? CreateLang.translateDirect("gui.attribute_filter.allow_list_disjunctive")
			: CreateLang.translateDirect("gui.attribute_filter.deny_list")).withStyle(EnumChatFormatting.GOLD));

		int count = 0;
		List<ItemAttribute.ItemAttributeEntry> attributes = filter.getOrDefault(AllDataComponents.ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES, List.of());
		for (ItemAttributeEntry attributeEntry : attributes) {
			ItemAttribute attribute = attributeEntry.attribute();
			if (attribute == null)
				continue;
			boolean inverted = attributeEntry.inverted();
			if (count > 3) {
				list.add(Component.literal("- ...")
					.withStyle(EnumChatFormatting.DARK_GRAY));
				break;
			}
			list.add(Component.literal("- ")
				.append(attribute.format(inverted)));
			count++;
		}

		if (count == 0)
			return Collections.emptyList();

		return list;
	}

	@Override
	public Container createMenu(int id, InventoryPlayer inv, EntityPlayer player) {
		return AttributeFilterMenu.create(id, inv, player.getMainHandItem());
	}

	@Override
	public List<DataComponentType<?>> getComponentTypes() {
		return List.of(AllDataComponents.ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES, AllDataComponents.ATTRIBUTE_FILTER_WHITELIST_MODE);
	}

	@Override
	public DataComponentType<?> getComponentType() {
		return AllDataComponents.ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES;
	}

	@Override
	public FilterItemStack makeStackWrapper(ItemStack filter) {
		return new AttributeFilterItemStack(filter);
	}

	@Override
	public ItemStack[] getFilterItems(ItemStack stack) {
		AttributeFilterWhitelistMode whitelistMode = stack.get(AllDataComponents.ATTRIBUTE_FILTER_WHITELIST_MODE);
		List<ItemAttribute.ItemAttributeEntry> attributes = stack.getOrDefault(AllDataComponents.ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES, List.of());

		if (whitelistMode == AttributeFilterWhitelistMode.WHITELIST_DISJ && attributes.size() == 1) {
			ItemAttribute attribute = attributes.getFirst().attribute();
			if (attribute instanceof InTagAttribute(TagKey<Item> tag)) {
				List<ItemStack> stacks = new ArrayList<>();
				for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
					stacks.add(ItemStacks.of(holder.value()));
				}
				return stacks.toArray(ItemStack[]::new);
			}
		}
		return new ItemStack[0];
	}
}
