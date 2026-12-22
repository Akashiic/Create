package com.akashic.modern.world.item.crafting;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.ResourceLocation;

/**
 * As receitas da fogueira. O jogo moderno assa nela o mesmo que no defumador, seis vezes mais devagar, então as que um
 * arquivo não define saem das dele, inclusive para as comidas de outros mods.
 */
final class CampfireRecipes implements RecipeSource<SingleRecipeInput, CampfireCookingRecipe> {

    private static final int TIME = 600;

    private final RecipeManager recipes;
    private List<RecipeHolder<SmokingRecipe>> lastSmoking = List.of();
    private List<RecipeHolder<CampfireCookingRecipe>> lastOwn = List.of();
    private List<RecipeHolder<CampfireCookingRecipe>> all = List.of();

    CampfireRecipes(RecipeManager recipes) {
        this.recipes = recipes;
    }

    @Override
    public synchronized List<RecipeHolder<CampfireCookingRecipe>> all() {
        List<RecipeHolder<CampfireCookingRecipe>> own = recipes.own(RecipeType.CAMPFIRE_COOKING);
        // A lista do defumador só é outra quando algo mudou nela, e volta idêntica quando não.
        List<RecipeHolder<SmokingRecipe>> smoking = recipes.getAllRecipesFor(RecipeType.SMOKING);
        if (own == lastOwn && smoking == lastSmoking) return all;
        List<RecipeHolder<CampfireCookingRecipe>> found = new ArrayList<>(own);
        for (RecipeHolder<SmokingRecipe> holder : smoking) found.add(slower(holder));
        lastOwn = own;
        lastSmoking = smoking;
        return all = List.copyOf(found);
    }

    private static RecipeHolder<CampfireCookingRecipe> slower(RecipeHolder<SmokingRecipe> holder) {
        SmokingRecipe recipe = holder.value();
        ResourceLocation name = holder.id();
        return new RecipeHolder<>(
            new ResourceLocation(name.getResourceDomain(), "campfire_cooking/" + name.getResourcePath()),
            new CampfireCookingRecipe(
                recipe.getGroup(),
                recipe.category(),
                recipe.getIngredients()
                    .get(0),
                recipe.getResultItem(),
                recipe.getExperience(),
                TIME));
    }
}
