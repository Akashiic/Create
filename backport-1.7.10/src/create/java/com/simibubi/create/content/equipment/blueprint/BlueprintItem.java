package com.simibubi.create.content.equipment.blueprint;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.logistics.filter.AttributeFilterWhitelistMode;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute.ItemAttributeEntry;
import com.simibubi.create.content.logistics.item.filter.attribute.attributes.InTagAttribute;
import com.simibubi.create.foundation.item.ItemHelper;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.NonNullList;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.tags.ItemTags;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.entity.EntityType;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.component.CustomData;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.item.crafting.Ingredient;
import com.akashic.modern.world.item.crafting.Ingredient.ItemValue;
import com.akashic.modern.world.item.crafting.Ingredient.TagValue;
import com.akashic.modern.world.item.crafting.Ingredient.Value;
import com.akashic.modern.world.item.crafting.Recipe;
import com.akashic.modern.world.item.crafting.ShapedRecipe;
import net.minecraft.world.World;

import com.akashic.modern.neoforge.common.crafting.CompoundIngredient;
import com.akashic.modern.neoforge.items.ItemStackHandler;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.ModernItem;

public class BlueprintItem extends ModernItem {

	public BlueprintItem(ItemProperties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Direction face = ctx.getClickedFace();
		EntityPlayer player = ctx.getPlayer();
		ItemStack stack = ctx.getItemInHand();
		BlockPos pos = ctx.getClickedPos()
			.relative(face);

		if (player != null && !player.mayUseItemAt(pos, face, stack))
			return InteractionResult.FAIL;

		World world = ctx.getLevel();
		com.akashic.modern.world.entity.ModernHangingEntity hangingentity = new BlueprintEntity(world, pos, face, face.getAxis()
			.isHorizontal() ? Direction.DOWN : ctx.getHorizontalDirection());
		CustomData customData = stack.get(DataComponents.CUSTOM_DATA);

		if (customData != null)
			EntityType.updateCustomEntityTag(world, player, hangingentity, customData);
		if (!hangingentity.survives())
			return InteractionResult.CONSUME;
		if (!world.isRemote) {
			hangingentity.playPlacementSound();
			world.addFreshEntity(hangingentity);
		}

		stack.shrink(1);
		return InteractionResult.sidedSuccess(world.isRemote);
	}

	public static void assignCompleteRecipe(World level, ItemStackHandler inv, Recipe<?> recipe) {
		NonNullList<Ingredient> ingredients = recipe.getIngredients();

		for (int i = 0; i < 9; i++)
			inv.setStackInSlot(i, ItemStacks.EMPTY);
		inv.setStackInSlot(9, recipe.getResultItem());

		if (recipe instanceof ShapedRecipe shapedRecipe) {
			for (int row = 0; row < shapedRecipe.getHeight(); row++)
				for (int col = 0; col < shapedRecipe.getWidth(); col++)
					inv.setStackInSlot(row * 3 + col,
						convertIngredientToFilter(ingredients.get(row * shapedRecipe.getWidth() + col)));
		} else {
			for (int i = 0; i < ingredients.size(); i++)
				inv.setStackInSlot(i, convertIngredientToFilter(ingredients.get(i)));
		}
	}

	private static ItemStack convertIngredientToFilter(Ingredient ingredient) {
		boolean isCompoundIngredient = ingredient.getCustomIngredient() instanceof CompoundIngredient;
		Value[] acceptedItems = ingredient.values;
		if (acceptedItems == null || acceptedItems.length > 18)
			return ItemStacks.EMPTY;
		if (acceptedItems.length == 0)
			return ItemStacks.EMPTY;
		if (acceptedItems.length == 1)
			return convertIItemListToFilter(acceptedItems[0], isCompoundIngredient);

		ItemStack result = AllItems.FILTER.asStack();
		ItemStackHandler filterItems = AllItems.FILTER.get().getFilterItemHandler(result);
		for (int i = 0; i < acceptedItems.length; i++)
			filterItems.setStackInSlot(i, convertIItemListToFilter(acceptedItems[i], isCompoundIngredient));
		result.set(AllDataComponents.FILTER_ITEMS, ItemHelper.containerContentsFromHandler(filterItems));
		return result;
	}

	private static ItemStack convertIItemListToFilter(Value itemList, boolean isCompoundIngredient) {
		Collection<ItemStack> stacks = itemList.getItems();
		if (itemList instanceof ItemValue) {
			for (ItemStack itemStack : stacks)
				return itemStack;
		}

		if (itemList instanceof TagValue tagValue) {
			ItemStack filterItem = AllItems.ATTRIBUTE_FILTER.asStack();
			filterItem.set(AllDataComponents.ATTRIBUTE_FILTER_WHITELIST_MODE, AttributeFilterWhitelistMode.WHITELIST_DISJ);
			List<ItemAttributeEntry> attributes = new ArrayList<>();
			ItemAttribute at = new InTagAttribute(ItemTags.create(tagValue.tag().location()));
			attributes.add(new ItemAttribute.ItemAttributeEntry(at, false));
			filterItem.set(AllDataComponents.ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES, attributes);
			return filterItem;
		}

		if (isCompoundIngredient) {
			ItemStack result = AllItems.FILTER.asStack();
			ItemStackHandler filterItems = AllItems.FILTER.get().getFilterItemHandler(result);
			int i = 0;
			for (ItemStack itemStack : stacks) {
				if (i >= 18)
					break;
				filterItems.setStackInSlot(i++, itemStack);
			}
			result.set(AllDataComponents.FILTER_ITEMS, ItemHelper.containerContentsFromHandler(filterItems));
			result.set(AllDataComponents.FILTER_ITEMS_RESPECT_NBT, true);
			return result;
		}

		return ItemStacks.EMPTY;
	}

}
