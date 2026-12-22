package com.simibubi.create.content.logistics.filter;

import java.util.List;
import java.util.Objects;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllKeys;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.recipe.ItemCopyingRecipe.SupportsItemCopying;

import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.component.TypedDataComponent;
import com.akashic.modern.network.chat.CommonComponents;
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
import com.akashic.modern.world.item.TooltipFlag;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.ModernItem;

public abstract class FilterItem extends ModernItem implements MenuProvider, SupportsItemCopying {
	public static ListFilterItem regular(ItemProperties properties) {
		return new ListFilterItem(properties);
	}

	public static AttributeFilterItem attribute(ItemProperties properties) {
		return new AttributeFilterItem(properties);
	}

	public static PackageFilterItem address(ItemProperties properties) {
		return new PackageFilterItem(properties);
	}

	protected FilterItem(ItemProperties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() == null)
			return InteractionResult.PASS;
		return use(context.getLevel(), context.getPlayer(), context.getHand()).getResult();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
		if (AllKeys.shiftDown())
			return;
		List<Component> makeSummary = makeSummary(stack);
		if (makeSummary.isEmpty())
			return;
		tooltip.add(CommonComponents.SPACE);
		tooltip.addAll(makeSummary);
	}

	public abstract List<Component> makeSummary(ItemStack filter);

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

	@Override
	public abstract Container createMenu(int id, InventoryPlayer inv, EntityPlayer player);

	@Override
	public Component getDisplayName() {
		return getDescription();
	}

	public static boolean testDirect(ItemStack filter, ItemStack stack, boolean matchNBT) {
		if (matchNBT) {
			if (PackageItem.isPackage(filter) && PackageItem.isPackage(stack))
				return doPackagesHaveSameData(filter, stack);

			return ItemStacks.isSameItemSameComponents(filter, stack);
		}

		if (PackageItem.isPackage(filter) && PackageItem.isPackage(stack))
			return true;

		return ItemHelper.sameItem(filter, stack);
	}

	public static boolean doPackagesHaveSameData(ItemStack a, ItemStack b) {
		if (a.isEmpty())
			return false;
		if (!ItemStacks.isSameItemSameComponents(a, b))
			return false;
		for (TypedDataComponent<?> component : a.getComponents()) {
			DataComponentType<?> type = component.type();
			if (type.equals(AllDataComponents.PACKAGE_ORDER_DATA) ||
				type.equals(AllDataComponents.PACKAGE_ORDER_CONTEXT))
				continue;
			if (!Objects.equals(a.get(type), b.get(type)))
				return false;
		}
		return true;
	}

	/**
	 * For safe printing of filters via schematic
	 * @return The components stored on your filter item that are used in determining whether something matches the filter
	 */
	public List<DataComponentType<?>> getComponentTypes() {
		// TODO 6.1.0 make abstract
		return List.of(getComponentType());
	}

	public abstract DataComponentType<?> getComponentType();

	public abstract FilterItemStack makeStackWrapper(ItemStack filter);

	public abstract ItemStack[] getFilterItems(ItemStack stack);
}
