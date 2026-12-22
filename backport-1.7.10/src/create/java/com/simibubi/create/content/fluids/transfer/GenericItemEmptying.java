package com.simibubi.create.content.fluids.transfer;

import java.util.List;
import java.util.Optional;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.fluids.potion.PotionFluidHandler;

import net.createmod.catnip.data.Pair;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.crafting.Recipe;
import com.akashic.modern.world.item.crafting.RecipeHolder;
import com.akashic.modern.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.World;

import com.akashic.modern.neoforge.capabilities.Capabilities;
import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandler.FluidAction;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandlerItem;
import com.akashic.modern.world.item.ItemStacks;

public class GenericItemEmptying {

	public static boolean canItemBeEmptied(World world, ItemStack stack) {
		if (PotionFluidHandler.isPotionItem(stack))
			return true;

		if (AllRecipeTypes.EMPTYING.find(new SingleRecipeInput(stack), world)
			.isPresent())
			return true;

		IFluidHandlerItem capability = stack.getCapability(Capabilities.FluidHandler.ITEM);
		if (capability == null)
			return false;
		for (int i = 0; i < capability.getTanks(); i++) {
			if (capability.getFluidInTank(i)
				.getAmount() > 0)
				return true;
		}
		return false;
	}

	public static Pair<FluidStack, ItemStack> emptyItem(World level, ItemStack stack, boolean simulate) {
		FluidStack resultingFluid = FluidStack.EMPTY;
		ItemStack resultingItem = ItemStacks.EMPTY;

		if (PotionFluidHandler.isPotionItem(stack))
			return PotionFluidHandler.emptyPotion(stack, simulate);

		Optional<RecipeHolder<Recipe<SingleRecipeInput>>> recipe = AllRecipeTypes.EMPTYING.find(new SingleRecipeInput(stack), level);
		if (recipe.isPresent()) {
			EmptyingRecipe emptyingRecipe = (EmptyingRecipe) recipe.get().value();
			List<ItemStack> results = emptyingRecipe.rollResults(level.rand);
			if (!simulate)
				stack.shrink(1);
			resultingItem = results.isEmpty() ? ItemStacks.EMPTY : results.get(0);
			resultingFluid = emptyingRecipe.getResultingFluid();
			return Pair.of(resultingFluid, resultingItem);
		}

		ItemStack split = stack.copy();
		split.setCount(1);
		IFluidHandlerItem capability = split.getCapability(Capabilities.FluidHandler.ITEM);
		if (capability == null)
			return Pair.of(resultingFluid, resultingItem);
		resultingFluid = capability.drain(1000, simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE);
		resultingItem = capability.getContainer()
			.copy();
		if (!simulate)
			stack.shrink(1);

		return Pair.of(resultingFluid, resultingItem);
	}

}
