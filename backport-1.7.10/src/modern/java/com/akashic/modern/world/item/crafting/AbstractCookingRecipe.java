package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.NonNullList;

/** Receita de fornalha e parentes. */
public abstract class AbstractCookingRecipe implements Recipe<SingleRecipeInput> {

    protected final RecipeType<?> type;
    protected final CookingBookCategory category;
    protected final String group;
    protected final Ingredient ingredient;
    protected final ItemStack result;
    protected final float experience;
    protected final int cookingTime;

    public AbstractCookingRecipe(RecipeType<?> type, String group, CookingBookCategory category, Ingredient ingredient,
        ItemStack result, float experience, int cookingTime) {
        this.type = type;
        this.group = group;
        this.category = category;
        this.ingredient = ingredient;
        this.result = result;
        this.experience = experience;
        this.cookingTime = cookingTime;
    }

    @Override
    public boolean matches(SingleRecipeInput input, World level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    public float getExperience() {
        return experience;
    }

    @Override
    public ItemStack getResultItem() {
        return result;
    }

    @Override
    public String getGroup() {
        return group;
    }

    /** Em ticks. */
    public int getCookingTime() {
        return cookingTime;
    }

    @Override
    public RecipeType<?> getType() {
        return type;
    }

    public CookingBookCategory category() {
        return category;
    }

    @FunctionalInterface
    public interface Factory<T extends AbstractCookingRecipe> {

        T create(String group, CookingBookCategory category, Ingredient ingredient, ItemStack result, float experience,
            int cookingTime);
    }
}
