package com.simibubi.create.foundation.recipe;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.kinetics.deployer.ManualApplicationRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.crafting.Recipe;
import net.minecraft.world.World;
import com.akashic.modern.world.item.ItemStacks;

public class RecipeApplier {
	public static void applyRecipeOn(EntityItem entity, Recipe<?> recipe, boolean returnProcessingRemainder) {
		List<ItemStack> stacks = applyRecipeOn(entity.level(), entity.getItem(), recipe, returnProcessingRemainder);
		if (stacks.isEmpty()) {
			entity.discard();
			return;
		}
		entity.setItem(stacks.removeFirst());
		for (ItemStack additional : stacks) {
			EntityItem entityIn = new EntityItem(entity.level(), entity.getX(), entity.getY(), entity.getZ(), additional);
			entityIn.setDeltaMovement(entity.getDeltaMovement());
			entity.level().addFreshEntity(entityIn);
		}
	}

	public static List<ItemStack> applyRecipeOn(World level, ItemStack stackIn, Recipe<?> recipe, boolean returnProcessingRemainder) {
		List<ItemStack> stacks;

		if (recipe instanceof ProcessingRecipe<?, ?> pr) {
			stacks = new ArrayList<>();
			for (int i = 0; i < stackIn.getCount(); i++) {
				List<ProcessingOutput> outputs =
					pr instanceof ManualApplicationRecipe mar ? mar.getRollableResults() : pr.getRollableResults();
				for (ItemStack stack : pr.rollResults(outputs, level.rand)) {
					for (ItemStack previouslyRolled : stacks) {
						if (stack.isEmpty())
							continue;
						if (!ItemStacks.isSameItemSameComponents(stack, previouslyRolled))
							continue;
						int amount = Math.min(previouslyRolled.getMaxStackSize() - previouslyRolled.getCount(),
							stack.getCount());
						previouslyRolled.grow(amount);
						stack.shrink(amount);
					}

					if (stack.isEmpty())
						continue;

					stacks.add(stack);
				}
				if (returnProcessingRemainder && stackIn.hasCraftingRemainingItem()) {
					ItemHelper.addToList(stackIn.getCraftingRemainingItem(), stacks);
				}

			}
		} else {
			ItemStack out = recipe.getResultItem()
				.copy();
			stacks = ItemHelper.multipliedOutput(stackIn, out);
		}

		return stacks;
	}
}
