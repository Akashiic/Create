package createdev;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;

import com.akashic.modern.core.EtFuturumRecipes;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.crafting.AbstractCookingRecipe;
import com.akashic.modern.world.item.crafting.CraftingInput;
import com.akashic.modern.world.item.crafting.CraftingRecipe;
import com.akashic.modern.world.item.crafting.Ingredient;
import com.akashic.modern.world.item.crafting.RecipeHolder;
import com.akashic.modern.world.item.crafting.RecipeManager;
import com.akashic.modern.world.item.crafting.RecipeType;
import com.akashic.modern.world.item.crafting.ShapedRecipe;
import com.akashic.modern.world.item.crafting.SingleRecipeInput;

/** Faz cada receita pelos dois caminhos, o do jogo e o do port, e anota as que não dão o mesmo. */
final class RecipeCheck {

    private static final RecipeManager RECIPES = RecipeManager.get();

    private RecipeCheck() {}

    static void run() {
        World level = DimensionManager.getWorld(0);
        try (PrintWriter out = new PrintWriter("receitas-conferidas.txt", StandardCharsets.UTF_8)) {
            Map<String, Integer> kinds = new TreeMap<>();
            Map<ResourceLocation, Integer> names = new HashMap<>();
            for (RecipeHolder<?> r : RECIPES.getRecipes()) {
                kinds.merge(
                    r.id()
                        .getResourceDomain() + " "
                        + r.value()
                            .getType(),
                    1,
                    Integer::sum);
                names.merge(r.id(), 1, Integer::sum);
                if (RECIPES.byKey(r.id())
                    .orElse(null) != r) out.println("SEM NOME " + r.id());
            }
            out.println("quantas " + kinds);
            names.forEach((name, n) -> { if (n > 1) out.println("REPETIDA " + name + " " + n); });
            crafting(out, level);
            cooking(out, level, "fornalha", RecipeType.SMELTING);
            cooking(out, level, "alto-forno", RecipeType.BLASTING);
            cooking(out, level, "defumador", RecipeType.SMOKING);
            samples(out, level);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void crafting(PrintWriter out, World level) {
        int same = 0;
        int special = 0;
        int empty = 0;
        int big = 0;
        for (RecipeHolder<CraftingRecipe> holder : RECIPES.getAllRecipesFor(RecipeType.CRAFTING)) {
            List<Ingredient> ingredients = holder.value()
                .getIngredients();
            if (ingredients.isEmpty()) {
                special++;
                continue;
            }
            if (holder.value()
                .isIncomplete()) {
                empty++;
                continue;
            }
            int width = holder.value() instanceof ShapedRecipe s ? s.getWidth() : Math.min(3, ingredients.size());
            int height = (ingredients.size() + width - 1) / width;
            if (width > 3 || height > 3) {
                big++;
                continue;
            }
            List<ItemStack> items = new ArrayList<>();
            InventoryCrafting grid = grid();
            for (int i = 0; i < width * height; i++) {
                Ingredient wanted = i < ingredients.size() ? ingredients.get(i) : Ingredient.EMPTY;
                ItemStack item = wanted.isEmpty() ? ItemStacks.EMPTY : wanted.getItems()[0].copyWithCount(1);
                items.add(item);
                grid.setInventorySlotContents(i % width + i / width * 3, ItemStacks.unwrap(item));
            }
            CraftingInput input = CraftingInput.of(width, height, items);
            ItemStack game = ItemStacks.wrap(
                CraftingManager.getInstance()
                    .findMatchingRecipe(grid, level));
            Optional<RecipeHolder<CraftingRecipe>> found = RECIPES.getRecipeFor(RecipeType.CRAFTING, input, level);
            ItemStack port = found.map(
                r -> r.value()
                    .assemble(input))
                .orElse(ItemStacks.EMPTY);
            boolean self = holder.value()
                .matches(input, level);
            ItemStack made = self ? holder.value()
                .assemble(input) : ItemStacks.EMPTY;
            if (self && ItemStacks.matches(game, port) && ItemStacks.matches(made, port)) same++;
            else out.println(
                "DIFERENTE " + holder.id()
                    + " serve "
                    + self
                    + " faz "
                    + text(made)
                    + " jogo "
                    + text(game)
                    + " port "
                    + text(port)
                    + " por "
                    + found.map(RecipeHolder::id)
                        .orElse(null)
                    + " com "
                    + items.stream()
                        .map(RecipeCheck::text)
                        .toList());
        }
        out.println(
            "bancada: " + same + " iguais, " + special + " especiais, " + empty + " incompletas, " + big + " grandes");
    }

    private static <T extends AbstractCookingRecipe> void cooking(PrintWriter out, World level, String name,
        RecipeType<T> type) {
        EtFuturumRecipes.Furnace block = type == RecipeType.SMELTING ? null
            : type == RecipeType.BLASTING ? EtFuturumRecipes.blastFurnace() : EtFuturumRecipes.smoker();
        int same = 0;
        for (RecipeHolder<T> holder : RECIPES.getAllRecipesFor(type)) for (ItemStack input : holder.value()
            .getIngredients()
            .get(0)
            .getItems()) {
            ItemStack game = ItemStacks.wrap(
                block != null ? block.result(input)
                    : FurnaceRecipes.smelting()
                        .getSmeltingResult(input));
            RecipeHolder<T> found = RECIPES.getRecipeFor(type, new SingleRecipeInput(input), level)
                .orElse(null);
            if (found == holder && ItemStacks.matches(
                game,
                holder.value()
                    .getResultItem()))
                same++;
            else out.println(
                "DIFERENTE " + holder.id()
                    + " com "
                    + text(input)
                    + " jogo "
                    + text(game)
                    + " port "
                    + (found == null ? null
                        : found.id() + " "
                            + text(
                                found.value()
                                    .getResultItem())));
        }
        out.println(name + ": " + same + " iguais");
    }

    private static void samples(PrintWriter out, World level) {
        craft(out, level, "conserto", 2, new ItemStack(Items.iron_pickaxe, 1, 200), new ItemStack(Items.iron_pickaxe, 1, 150));
        craft(out, level, "tingir", 2, new ItemStack(Items.leather_chestplate), new ItemStack(Items.dye, 1, 1));
        craft(out, level, "foguete", 2, new ItemStack(Items.paper), new ItemStack(Items.gunpowder));
        craft(out, level, "bolo", 3, new ItemStack(Items.milk_bucket), new ItemStack(Items.milk_bucket),
            new ItemStack(Items.milk_bucket), new ItemStack(Items.sugar), new ItemStack(Items.egg),
            new ItemStack(Items.sugar), new ItemStack(Items.wheat), new ItemStack(Items.wheat), new ItemStack(Items.wheat));
        for (Object[] c : new Object[][] { { RecipeType.SMELTING, new ItemStack(Blocks.iron_ore) },
            { RecipeType.BLASTING, new ItemStack(Blocks.iron_ore) }, { RecipeType.BLASTING, new ItemStack(Blocks.sand) },
            { RecipeType.SMOKING, new ItemStack(Items.beef) }, { RecipeType.SMOKING, new ItemStack(Blocks.iron_ore) },
            { RecipeType.SMELTING, new ItemStack(Blocks.log, 1, 2) } }) {
            @SuppressWarnings("unchecked")
            RecipeType<AbstractCookingRecipe> type = (RecipeType<AbstractCookingRecipe>) c[0];
            ItemStack input = (ItemStack) c[1];
            out.println(
                "exemplo " + type
                    + " "
                    + text(input)
                    + " = "
                    + RECIPES.getRecipeFor(type, new SingleRecipeInput(input), level)
                        .map(
                            r -> r.id() + " "
                                + text(
                                    r.value()
                                        .getResultItem())
                                + " xp "
                                + r.value()
                                    .getExperience()
                                + " em "
                                + r.value()
                                    .getCookingTime())
                        .orElse("nada"));
        }
    }

    private static void craft(PrintWriter out, World level, String name, int width, ItemStack... items) {
        CraftingInput input = CraftingInput.of(width, items.length / width, List.of(items));
        out.println(
            "exemplo " + name
                + " = "
                + RECIPES.getRecipeFor(RecipeType.CRAFTING, input, level)
                    .map(
                        r -> r.id() + " "
                            + text(
                                r.value()
                                    .assemble(input))
                            + " sobra "
                            + r.value()
                                .getRemainingItems(input)
                                .stream()
                                .map(RecipeCheck::text)
                                .toList())
                    .orElse("nada"));
    }

    private static InventoryCrafting grid() {
        return new InventoryCrafting(new Container() {

            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return false;
            }
        }, 3, 3);
    }

    private static String text(ItemStack stack) {
        return stack.isEmpty() ? "nada"
            : Item.itemRegistry.getNameForObject(stack.getItem()) + "@"
                + stack.getItemDamage()
                + (stack.stackSize == 1 ? "" : " x" + stack.stackSize);
    }
}
