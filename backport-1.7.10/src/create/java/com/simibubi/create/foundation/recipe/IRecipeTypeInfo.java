package com.simibubi.create.foundation.recipe;

import net.minecraft.util.ResourceLocation;
import com.akashic.modern.world.item.crafting.Recipe;
import com.akashic.modern.world.item.crafting.RecipeInput;
import com.akashic.modern.world.item.crafting.RecipeSerializer;
import com.akashic.modern.world.item.crafting.RecipeType;

public interface IRecipeTypeInfo {

	ResourceLocation getId();

	<T extends RecipeSerializer<?>> T getSerializer();

	<I extends RecipeInput, R extends Recipe<I>> RecipeType<R> getType();

}
