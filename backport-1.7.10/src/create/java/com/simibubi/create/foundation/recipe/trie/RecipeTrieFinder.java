package com.simibubi.create.foundation.recipe.trie;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Predicate;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.simibubi.create.foundation.recipe.RecipeFinder;

import com.akashic.modern.server.packs.resources.ResourceManagerReloadListener;
import com.akashic.modern.world.item.crafting.Recipe;
import com.akashic.modern.world.item.crafting.RecipeHolder;
import net.minecraft.world.World;

public class RecipeTrieFinder {
	private static final Cache<Object, RecipeTrie<?>> CACHED_TRIES = CacheBuilder.newBuilder().build();

	public static RecipeTrie<?> get(Object cacheKey, World world, Predicate<RecipeHolder<? extends Recipe<?>>> conditions) throws ExecutionException {
		return CACHED_TRIES.get(cacheKey, () -> {
			List<RecipeHolder<? extends Recipe<?>>> list = RecipeFinder.get(cacheKey, world, conditions);

			RecipeTrie.Builder<Recipe<?>> builder = RecipeTrie.builder();
			for (RecipeHolder<? extends Recipe<?>> recipe : list) {
				builder.insert(recipe.value());
			}

			return builder.build();
		});
	}

	public static final ResourceManagerReloadListener LISTENER = resourceManager -> CACHED_TRIES.invalidateAll();
}
