package com.simibubi.create.content.processing.sequenced;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import com.simibubi.create.compat.jei.category.sequencedAssembly.SequencedAssemblySubCategory;

import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.item.crafting.Ingredient;
import com.akashic.modern.world.level.ItemLike;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforge.fluids.crafting.SizedFluidIngredient;

public interface IAssemblyRecipe {
	default boolean supportsAssembly() {
		return true;
	}

	@SideOnly(Side.CLIENT)
	Component getDescriptionForAssembly();

	void addRequiredMachines(Set<ItemLike> list);

	void addAssemblyIngredients(List<Ingredient> list);

	default void addAssemblyFluidIngredients(List<SizedFluidIngredient> list) {
	}

	Supplier<Supplier<SequencedAssemblySubCategory>> getJEISubCategory();
}
