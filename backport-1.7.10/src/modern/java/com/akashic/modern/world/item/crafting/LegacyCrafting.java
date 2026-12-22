package com.akashic.modern.world.item.crafting;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.RecipeFireworks;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.akashic.modern.core.NonNullList;
import com.akashic.modern.world.item.ItemStacks;

import cpw.mods.fml.relauncher.ReflectionHelper;

/** A lista da bancada, que todos os mods usam. É lida viva: o que um mod acrescenta ou tira vale na hora. */
final class LegacyCrafting implements RecipeSource<CraftingInput, CraftingRecipe> {

    private static final Field WIDTH = ReflectionHelper.findField(ShapedOreRecipe.class, "width");
    private static final Field HEIGHT = ReflectionHelper.findField(ShapedOreRecipe.class, "height");

    /** No jogo moderno o conserto de dois itens iguais também é uma receita; no 1.7.10 está escrito na bancada. */
    private static final RecipeHolder<CraftingRecipe> REPAIR = new RecipeHolder<>(
        new ResourceLocation("repair_item"),
        new Repair());

    /** Tudo o que se sabe da lista num momento. */
    private record Snapshot(IRecipe[] from, List<RecipeHolder<CraftingRecipe>> holders,
        Map<ResourceLocation, RecipeHolder<CraftingRecipe>> byName) {}

    private final List<IRecipe> bench;
    private Snapshot last;

    LegacyCrafting(List<IRecipe> bench) {
        this.bench = bench;
    }

    @Override
    public List<RecipeHolder<CraftingRecipe>> all() {
        return snapshot().holders;
    }

    @Override
    public Optional<RecipeHolder<CraftingRecipe>> byName(ResourceLocation name) {
        return Optional.ofNullable(snapshot().byName.get(name));
    }

    private synchronized Snapshot snapshot() {
        if (last != null && same(last.from)) return last;
        IRecipe[] now = bench.toArray(IRecipe[]::new);
        List<RecipeHolder<CraftingRecipe>> holders = new ArrayList<>(now.length + 2);
        holders.add(REPAIR);
        LegacyRecipes.Names names = new LegacyRecipes.Names();
        // Uma receita que já era conhecida continua sendo o mesmo objeto, porque as máquinas guardam a última usada.
        Map<IRecipe, RecipeHolder<CraftingRecipe>> known = new IdentityHashMap<>();
        if (last != null) for (RecipeHolder<CraftingRecipe> h : last.holders)
            if (h.value() instanceof Legacy legacy) known.put(legacy.legacy(), h);
        for (IRecipe recipe : now) {
            if (recipe == null) continue;
            if (recipe instanceof JsonCrafting json) holders.add(json.holder());
            else if (recipe instanceof RecipeFireworks) {
                holders.add(
                    new RecipeHolder<>(
                        new ResourceLocation("firework_rocket"),
                        new FireworkRocketRecipe(CraftingBookCategory.MISC)));
                holders.add(
                    new RecipeHolder<>(
                        new ResourceLocation("firework_star"),
                        new FireworkRocketRecipe.Star(CraftingBookCategory.MISC)));
            } else {
                CraftingRecipe value = known.containsKey(recipe) ? known.get(recipe)
                    .value() : wrap(recipe);
                ResourceLocation name = value.isSpecial() ? names.special(
                    "crafting",
                    recipe.getClass()
                        .getSimpleName())
                    : names.of("crafting", value.getResultItem());
                RecipeHolder<CraftingRecipe> before = known.get(recipe);
                holders.add(
                    before != null && before.id()
                        .equals(name) ? before : new RecipeHolder<>(name, value));
            }
        }
        Map<ResourceLocation, RecipeHolder<CraftingRecipe>> byName = new HashMap<>();
        for (RecipeHolder<CraftingRecipe> h : holders) byName.putIfAbsent(h.id(), h);
        return last = new Snapshot(now, List.copyOf(holders), byName);
    }

    private boolean same(IRecipe[] from) {
        if (from.length != bench.size()) return false;
        int i = 0;
        for (IRecipe recipe : bench) if (from[i++] != recipe) return false;
        return true;
    }

    private static CraftingRecipe wrap(IRecipe recipe) {
        if (recipe instanceof ShapedRecipes r && r.recipeItems.length == r.recipeWidth * r.recipeHeight)
            return new Shaped(recipe, Frame.of(r.recipeWidth, r.recipeHeight, r.recipeItems));
        if (recipe instanceof ShapelessRecipes r) return new Shapeless(recipe, ingredients(r.recipeItems));
        if (recipe instanceof ShapelessOreRecipe r) return new Shapeless(recipe, ingredients(r.getInput()));
        if (recipe instanceof ShapedOreRecipe r) try {
            int width = WIDTH.getInt(r);
            int height = HEIGHT.getInt(r);
            if (r.getInput().length == width * height) return new Shaped(recipe, Frame.of(width, height, r.getInput()));
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        return new Special(recipe);
    }

    private static NonNullList<Ingredient> ingredients(List<?> wanted) {
        NonNullList<Ingredient> all = NonNullList.create();
        for (Object o : wanted) all.add(LegacyRecipes.ingredient(o));
        return all;
    }

    /** Receita do 1.7.10 vestida de moderna. */
    private interface Legacy {

        IRecipe legacy();
    }

    /** As receitas com forma só olham três espaços para cada lado e aceitariam o que sobra numa grade maior. */
    private static boolean fits(CraftingInput input) {
        return input.width() <= 3 && input.height() <= 3;
    }

    private static ItemStack output(IRecipe recipe) {
        return ItemStacks.wrap(recipe.getRecipeOutput());
    }

    private static final class Shaped extends ShapedRecipe implements Legacy {

        private final IRecipe legacy;
        private final Frame frame;

        Shaped(IRecipe legacy, Frame frame) {
            super("", CraftingBookCategory.MISC, frame.pattern, ItemStacks.EMPTY);
            this.legacy = legacy;
            this.frame = frame;
        }

        @Override
        public IRecipe legacy() {
            return legacy;
        }

        @Override
        public ItemStack getResultItem() {
            return output(legacy);
        }

        /** A grade em que a receita serve, ou {@code null}. */
        private InventoryCrafting grid(CraftingInput input, World level) {
            if (!fits(input)) return null;
            InventoryCrafting grid = input.asLegacy(frame.left, frame.top);
            if (grid != null && legacy.matches(grid, level)) return grid;
            // Espelhada, a borda vazia fica do outro lado.
            if (frame.right == frame.left) return null;
            grid = input.asLegacy(frame.right, frame.top);
            return grid != null && legacy.matches(grid, level) ? grid : null;
        }

        @Override
        public boolean matches(CraftingInput input, World level) {
            return grid(input, level) != null;
        }

        @Override
        public ItemStack assemble(CraftingInput input) {
            InventoryCrafting grid = grid(input, null);
            return grid == null ? ItemStacks.EMPTY : ItemStacks.wrap(legacy.getCraftingResult(grid));
        }
    }

    /**
     * A forma de uma receita sem as bordas vazias, como no jogo moderno, e quantas colunas e linhas saíram.
     */
    private record Frame(ShapedRecipePattern pattern, int left, int right, int top) {

        static Frame of(int width, int height, Object[] items) {
            int left = width;
            int right = -1;
            int top = height;
            int bottom = -1;
            for (int i = 0; i < items.length; i++) {
                if (items[i] == null) continue;
                left = Math.min(left, i % width);
                right = Math.max(right, i % width);
                top = Math.min(top, i / width);
                bottom = Math.max(bottom, i / width);
            }
            if (right < 0) return new Frame(
                new ShapedRecipePattern(width, height, ingredients(Arrays.asList(items)), Optional.empty()),
                0,
                0,
                0);
            List<Object> inside = new ArrayList<>();
            for (int y = top; y <= bottom; y++) for (int x = left; x <= right; x++) inside.add(items[x + y * width]);
            return new Frame(
                new ShapedRecipePattern(right - left + 1, bottom - top + 1, ingredients(inside), Optional.empty()),
                left,
                width - 1 - right,
                top);
        }
    }

    private static final class Shapeless extends ShapelessRecipe implements Legacy {

        private final IRecipe legacy;

        Shapeless(IRecipe legacy, NonNullList<Ingredient> ingredients) {
            super("", CraftingBookCategory.MISC, ItemStacks.EMPTY, ingredients);
            this.legacy = legacy;
        }

        @Override
        public IRecipe legacy() {
            return legacy;
        }

        @Override
        public ItemStack getResultItem() {
            return output(legacy);
        }

        private static InventoryCrafting grid(CraftingInput input) {
            return fits(input) ? input.asLegacy() : input.asCompactLegacy();
        }

        @Override
        public boolean matches(CraftingInput input, World level) {
            InventoryCrafting grid = grid(input);
            return grid != null && legacy.matches(grid, level);
        }

        @Override
        public ItemStack assemble(CraftingInput input) {
            return ItemStacks.wrap(legacy.getCraftingResult(grid(input)));
        }
    }

    /** Receita de que só se sabe perguntar se serve. */
    private static final class Special extends CustomRecipe implements Legacy {

        private final IRecipe legacy;

        Special(IRecipe legacy) {
            super(CraftingBookCategory.MISC);
            this.legacy = legacy;
        }

        @Override
        public IRecipe legacy() {
            return legacy;
        }

        @Override
        public ItemStack getResultItem() {
            return output(legacy);
        }

        @Override
        public boolean matches(CraftingInput input, World level) {
            return fits(input) && legacy.matches(input.asLegacy(), level);
        }

        @Override
        public ItemStack assemble(CraftingInput input) {
            // Várias guardam o resultado ao serem perguntadas, e outra grade pode ter perguntado depois desta.
            legacy.matches(input.asLegacy(), null);
            return ItemStacks.wrap(legacy.getCraftingResult(input.asLegacy()));
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return width * height >= legacy.getRecipeSize();
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            throw new UnsupportedOperationException("Uma receita do 1.7.10 não é gravada: " + legacy.getClass());
        }
    }

    private static final class Repair extends CustomRecipe {

        Repair() {
            super(CraftingBookCategory.EQUIPMENT);
        }

        private static List<ItemStack> pair(CraftingInput input) {
            if (input.ingredientCount() != 2) return null;
            List<ItemStack> items = input.items()
                .stream()
                .filter(s -> !s.isEmpty())
                .toList();
            ItemStack first = items.get(0);
            ItemStack second = items.get(1);
            return first.getItem() == second.getItem() && first.getCount() == 1
                && second.getCount() == 1
                && first.getItem()
                    .isRepairable() ? items : null;
        }

        @Override
        public boolean matches(CraftingInput input, World level) {
            return pair(input) != null;
        }

        /** Soma o que resta dos dois e mais um vigésimo da vida do item. */
        @Override
        public ItemStack assemble(CraftingInput input) {
            List<ItemStack> items = pair(input);
            if (items == null) return ItemStacks.EMPTY;
            Item item = items.get(0)
                .getItem();
            int max = item.getMaxDamage();
            int left = max * 5 / 100;
            for (ItemStack stack : items) left += max - stack.getItemDamageForDisplay();
            return new ItemStack(item, 1, Math.max(0, max - left));
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return width * height >= 2;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            throw new UnsupportedOperationException("O conserto da bancada não é gravado");
        }
    }
}
