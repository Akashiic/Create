package com.simibubi.create.compat.jei;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.Create;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.crafting.Ingredient;
import com.akashic.modern.world.item.crafting.RecipeHolder;
import net.minecraft.world.World;

import com.akashic.modern.neoforge.items.wrapper.RecipeWrapper;

/**
 * Helper recipe type for displaying an item relationship in JEI
 */
public class ConversionRecipe extends StandardProcessingRecipe<RecipeWrapper> {

	static int counter = 0;

	public static RecipeHolder<ConversionRecipe> create(ItemStack from, ItemStack to) {
		ResourceLocation recipeId = Create.asResource("conversion_" + counter++);
		ConversionRecipe recipe = new Builder<>(ConversionRecipe::new, recipeId)
			.withItemIngredients(Ingredient.of(from))
			.withSingleItemOutput(to)
			.build();
		return new RecipeHolder<>(recipeId, recipe);
	}

	public ConversionRecipe(ProcessingRecipeParams params) {
		super(AllRecipeTypes.CONVERSION, params);
	}

	@Override
	public boolean matches(RecipeWrapper inv, World worldIn) {
		return false;
	}

	@Override
	protected int getMaxInputCount() {
		return 1;
	}

	@Override
	protected int getMaxOutputCount() {
		return 1;
	}

}
