package com.akashic.modern.world.item.crafting;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.RecipeFireworks;
import net.minecraft.world.World;

import com.akashic.modern.world.item.ItemStacks;

/** Foguete de fogos de artifício. No 1.7.10 ele divide a receita com as estrelas, que ficam em {@link Star}. */
public class FireworkRocketRecipe extends CustomRecipe {

    public FireworkRocketRecipe(CraftingBookCategory category) {
        super(category);
    }

    /** A receita do jogo guarda o resultado da última grade, então cada pergunta usa uma nova. */
    private static ItemStack result(CraftingInput input) {
        RecipeFireworks recipe = new RecipeFireworks();
        return recipe.matches(input.asLegacy(), null) ? ItemStacks.wrap(recipe.getCraftingResult(input.asLegacy()))
            : ItemStacks.EMPTY;
    }

    @Override
    public boolean matches(CraftingInput input, World level) {
        return result(input).getItem() == Items.fireworks;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return result(input);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public ItemStack getResultItem() {
        return new ItemStack(Items.fireworks);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.FIREWORK_ROCKET;
    }

    /** Estrela de fogos e as cores que ela ganha ao sumir. */
    public static class Star extends CustomRecipe {

        public Star(CraftingBookCategory category) {
            super(category);
        }

        @Override
        public boolean matches(CraftingInput input, World level) {
            return result(input).getItem() == Items.firework_charge;
        }

        @Override
        public ItemStack assemble(CraftingInput input) {
            return result(input);
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return width * height >= 2;
        }

        @Override
        public ItemStack getResultItem() {
            return new ItemStack(Items.firework_charge);
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return RecipeSerializer.FIREWORK_STAR;
        }
    }
}
