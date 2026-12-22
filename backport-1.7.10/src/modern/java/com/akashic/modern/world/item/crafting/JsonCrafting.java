package com.akashic.modern.world.item.crafting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.RecipeSorter.Category;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.akashic.modern.world.item.ItemStacks;

/**
 * Receitas dos arquivos na lista da bancada do 1.7.10. São das classes do Forge para os outros mods, como o NEI,
 * saberem mostrá-las; quem decide se servem e o que fazem é a receita moderna.
 */
interface JsonCrafting extends IRecipe {

    RecipeHolder<CraftingRecipe> holder();

    static IRecipe of(RecipeHolder<CraftingRecipe> holder) {
        if (holder.value() instanceof ShapedRecipe shaped) return new Shaped(holder, shaped);
        if (holder.value() instanceof ShapelessRecipe shapeless) return new Shapeless(holder, shapeless);
        return new Special(holder);
    }

    static void registerSorting() {
        RecipeSorter.register("create:shaped", Shaped.class, Category.SHAPED, "after:forge:shapedore before:minecraft:shapeless");
        RecipeSorter.register("create:shapeless", Shapeless.class, Category.SHAPELESS, "after:forge:shapelessore");
        RecipeSorter.register("create:special", Special.class, Category.SHAPELESS, "after:minecraft:shapeless");
    }

    private static boolean test(RecipeHolder<CraftingRecipe> holder, InventoryCrafting grid, World level) {
        CraftingInput input = CraftingInput.ofLegacy(grid);
        return !input.isEmpty() && holder.value()
            .matches(input, level);
    }

    private static ItemStack craft(RecipeHolder<CraftingRecipe> holder, InventoryCrafting grid) {
        return ItemStacks.unwrap(
            holder.value()
                .assemble(CraftingInput.ofLegacy(grid)));
    }

    /** O ingrediente como as receitas do Forge o guardam: nada, um item ou uma lista. */
    private static Object display(Ingredient ingredient) {
        if (ingredient.isEmpty()) return null;
        ItemStack[] items = ingredient.getItems();
        return items.length == 1 ? items[0] : new ArrayList<>(Arrays.asList(items));
    }

    final class Shaped extends ShapedOreRecipe implements JsonCrafting {

        private final RecipeHolder<CraftingRecipe> holder;

        Shaped(RecipeHolder<CraftingRecipe> holder, ShapedRecipe recipe) {
            super(recipe.getResultItem(), outline(recipe));
            this.holder = holder;
            List<Ingredient> ingredients = recipe.getIngredients();
            for (int i = 0; i < ingredients.size(); i++) getInput()[i] = display(ingredients.get(i));
        }

        /** O construtor só serve para dar o tamanho; os itens de verdade entram depois. */
        private static Object[] outline(ShapedRecipe recipe) {
            Object[] rows = new Object[recipe.getHeight() + 2];
            Arrays.fill(rows, "x".repeat(recipe.getWidth()));
            rows[rows.length - 2] = 'x';
            rows[rows.length - 1] = Blocks.stone;
            return rows;
        }

        @Override
        public RecipeHolder<CraftingRecipe> holder() {
            return holder;
        }

        @Override
        public boolean matches(InventoryCrafting grid, World level) {
            return test(holder, grid, level);
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting grid) {
            return craft(holder, grid);
        }
    }

    final class Shapeless extends ShapelessOreRecipe implements JsonCrafting {

        private final RecipeHolder<CraftingRecipe> holder;

        Shapeless(RecipeHolder<CraftingRecipe> holder, ShapelessRecipe recipe) {
            super(recipe.getResultItem());
            this.holder = holder;
            for (Ingredient i : recipe.getIngredients()) getInput().add(display(i));
        }

        @Override
        public RecipeHolder<CraftingRecipe> holder() {
            return holder;
        }

        @Override
        public boolean matches(InventoryCrafting grid, World level) {
            return test(holder, grid, level);
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting grid) {
            return craft(holder, grid);
        }
    }

    /** O resultado depende dos itens usados, então não há o que mostrar numa lista. */
    record Special(RecipeHolder<CraftingRecipe> holder) implements JsonCrafting {

        @Override
        public boolean matches(InventoryCrafting grid, World level) {
            return test(holder, grid, level);
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting grid) {
            return craft(holder, grid);
        }

        @Override
        public int getRecipeSize() {
            return 2;
        }

        @Override
        public ItemStack getRecipeOutput() {
            return ItemStacks.unwrap(
                holder.value()
                    .getResultItem());
        }
    }
}
