package com.simibubi.create.content.logistics.filter;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;

import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.inventory.ClickType;
import com.akashic.modern.world.inventory.MenuType;
import com.akashic.modern.world.inventory.Slot;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.Items;

import com.akashic.modern.neoforge.items.ItemStackHandler;
import com.akashic.modern.neoforge.items.SlotItemHandler;
import com.akashic.modern.world.item.ItemStacks;

public class AttributeFilterMenu extends AbstractFilterMenu {

	AttributeFilterWhitelistMode whitelistMode;
	List<ItemAttribute.ItemAttributeEntry> selectedAttributes;

	public AttributeFilterMenu(MenuType<?> type, int id, InventoryPlayer inv, RegistryFriendlyByteBuf extraData) {
		super(type, id, inv, extraData);
	}

	public AttributeFilterMenu(MenuType<?> type, int id, InventoryPlayer inv, ItemStack stack) {
		super(type, id, inv, stack);
	}

	public static AttributeFilterMenu create(int id, InventoryPlayer inv, ItemStack stack) {
		return new AttributeFilterMenu(AllMenuTypes.ATTRIBUTE_FILTER.get(), id, inv, stack);
	}

	public void appendSelectedAttribute(ItemAttribute itemAttribute, boolean inverted) {
		selectedAttributes.add(new ItemAttribute.ItemAttributeEntry(itemAttribute, inverted));
	}

	@Override
	protected void init(InventoryPlayer inv, ItemStack contentHolder) {
		super.init(inv, contentHolder);
		ItemStack stack = ItemStacks.of(Items.NAME_TAG);
		stack.set(DataComponents.CUSTOM_NAME, Component.literal("Selected Tags").withStyle(EnumChatFormatting.RESET, EnumChatFormatting.BLUE));
		ghostInventory.setStackInSlot(1, stack);
	}

	@Override
	protected int getPlayerInventoryXOffset() {
		return 51;
	}

	@Override
	protected int getPlayerInventoryYOffset() {
		return 107;
	}

	@Override
	protected void addFilterSlots() {
		this.addSlot(new SlotItemHandler(ghostInventory, 0, 16, 27));
		this.addSlot(new SlotItemHandler(ghostInventory, 1, 16, 62) {
			@Override
			public boolean mayPickup(EntityPlayer playerIn) {
				return false;
			}
		});
	}

	@Override
	protected ItemStackHandler createGhostInventory() {
		return new ItemStackHandler(2);
	}

	@Override
	public void clearContents() {
		selectedAttributes.clear();
	}

	@Override
	public void clicked(int slotId, int dragType, ClickType clickTypeIn, EntityPlayer player) {
		if (slotId == 37)
			return;
		super.clicked(slotId, dragType, clickTypeIn, player);
	}

	@Override
	public boolean canDragTo(Slot slotIn) {
		if (slotIn.index == 37)
			return false;
		return super.canDragTo(slotIn);
	}

	@Override
	public boolean canTakeItemForPickAll(ItemStack stack, Slot slotIn) {
		if (slotIn.index == 37)
			return false;
		return super.canTakeItemForPickAll(stack, slotIn);
	}

	@Override
	public ItemStack quickMoveStack(EntityPlayer playerIn, int index) {
		if (index == 37)
			return ItemStacks.EMPTY;
		if (index == 36) {
			ghostInventory.setStackInSlot(37, ItemStacks.EMPTY);
			return ItemStacks.EMPTY;
		}
		if (index < 36) {
			Slot slot = this.slots.get(index);
			ItemStack stackToInsert = slot.getItem();
			ItemStack copy = stackToInsert.copy();
			copy.setCount(1);
			ghostInventory.setStackInSlot(0, copy);
		}
		return ItemStacks.EMPTY;
	}

	@Override
	protected void initAndReadInventory(ItemStack filterItem) {
		super.initAndReadInventory(filterItem);
		selectedAttributes = new ArrayList<>();
		whitelistMode = filterItem.getOrDefault(AllDataComponents.ATTRIBUTE_FILTER_WHITELIST_MODE, AttributeFilterWhitelistMode.WHITELIST_DISJ);
		List<ItemAttribute.ItemAttributeEntry> attributes = filterItem.getOrDefault(AllDataComponents.ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES, List.of());
		selectedAttributes.addAll(attributes);
	}

	@Override
	protected void saveData(ItemStack filterItem) {
		filterItem.set(AllDataComponents.ATTRIBUTE_FILTER_WHITELIST_MODE, whitelistMode);
		List<ItemAttribute.ItemAttributeEntry> attributes = new ArrayList<>();
		selectedAttributes.forEach(at -> {
			if (at == null)
				return;
			attributes.add(new ItemAttribute.ItemAttributeEntry(at.attribute(), at.inverted()));
		});
		filterItem.set(AllDataComponents.ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES, attributes);
	}

}
