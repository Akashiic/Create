package com.akashic.modern.world.item.crafting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.core.EtFuturumRecipes;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.item.ItemStacks;

/** Liga as receitas dos arquivos às listas do 1.7.10, nos dois sentidos. */
final class LegacyRecipes {

    private static final Logger LOGGER = LogManager.getLogger("Create");
    private static final String DOMAIN = "legacy";

    private LegacyRecipes() {}

    /** Põe as receitas do mod nas listas do jogo, passa a responder pelas que já estavam nelas e junta as que faltam. */
    @SuppressWarnings("unchecked")
    static void install(List<RecipeHolder<?>> loaded) {
        VanillaStonecutting.addTo(loaded);
        JsonCrafting.registerSorting();
        List<IRecipe> bench = CraftingManager.getInstance()
            .getRecipeList();
        LegacyCooking<SmeltingRecipe> smelting = LegacyCooking.smelting();
        LegacyCooking<BlastingRecipe> blasting = LegacyCooking.blasting();
        LegacyCooking<SmokingRecipe> smoking = LegacyCooking.smoking();
        int crafting = 0;
        for (RecipeHolder<?> holder : loaded) {
            Recipe<?> recipe = holder.value();
            if (recipe instanceof CraftingRecipe && recipe.getType() == RecipeType.CRAFTING) {
                bench.add(JsonCrafting.of((RecipeHolder<CraftingRecipe>) holder));
                crafting++;
            } else if (recipe instanceof SmeltingRecipe) smelting.add((RecipeHolder<SmeltingRecipe>) holder);
            else if (recipe instanceof BlastingRecipe) blasting.add((RecipeHolder<BlastingRecipe>) holder);
            else if (recipe instanceof SmokingRecipe) smoking.add((RecipeHolder<SmokingRecipe>) holder);
            else if (recipe instanceof SmithingTransformRecipe smithing) addSmithing(smithing);
        }
        RecipeManager recipes = RecipeManager.get();
        LegacyCrafting table = new LegacyCrafting(bench);
        recipes.setSource(RecipeType.CRAFTING, table);
        recipes.setSource(RecipeType.SMELTING, smelting);
        recipes.setSource(RecipeType.BLASTING, blasting);
        recipes.setSource(RecipeType.SMOKING, smoking);
        recipes.setSource(RecipeType.CAMPFIRE_COOKING, new CampfireRecipes(recipes));
        LOGGER.info(
            "{} receitas do mod na bancada, que tem {}; fornalha {}, alto-forno {}, defumador {}",
            crafting,
            bench.size(),
            smelting.all()
                .size(),
            blasting.all()
                .size(),
            smoking.all()
                .size());
    }

    /** A bancada de ferraria do Et Futurum não tem lugar para o molde; uma receita que peça um não cabe nela. */
    private static void addSmithing(SmithingTransformRecipe recipe) {
        if (!recipe.template.isEmpty()) return;
        for (ItemStack base : recipe.base.getItems()) for (ItemStack addition : recipe.addition.getItems()) {
            ItemStack any = base.copy();
            // Uma ferramenta gasta também serve.
            if (!any.getHasSubtypes()) any.setItemDamage(Ingredient.ItemValue.ANY);
            EtFuturumRecipes.addSmithing(any, addition.copy(), recipe.result.copy());
        }
    }

    /** Dá nomes às receitas do 1.7.10, que não têm. A mesma lista dá sempre os mesmos nomes. */
    static final class Names {

        private final Map<String, Integer> used = new HashMap<>();

        /** Pelo item que a receita faz ou gasta. */
        ResourceLocation of(String kind, ItemStack stack) {
            if (stack.isEmpty()) return special(kind, "unknown");
            ResourceLocation item = BuiltInRegistries.ITEM.getKey(stack.getItem());
            String name = item == null ? "unknown" : item.getResourceDomain() + "/" + item.getResourcePath();
            return numbered(kind + "/" + name + "_" + stack.getItemDamage());
        }

        ResourceLocation special(String kind, String name) {
            return numbered(kind + "/special/" + name);
        }

        private ResourceLocation numbered(String path) {
            int before = used.merge(path, 1, Integer::sum) - 1;
            return new ResourceLocation(DOMAIN, before == 0 ? path : path + "_" + before);
        }
    }

    /** O que uma receita do Forge pede num espaço: nada, um item ou a lista de um nome do dicionário de minérios. */
    @SuppressWarnings("unchecked")
    static Ingredient ingredient(Object wanted) {
        // Há mods que registram a receita mesmo com o item desligado. Ela pede algo que não existe, e não um espaço vazio.
        if (wanted instanceof ItemStack stack)
            return stack.isEmpty() ? new OreValue(List.of()).toIngredient() : exact(stack);
        if (wanted instanceof List<?> list) return new OreValue((List<ItemStack>) list).toIngredient();
        return Ingredient.EMPTY;
    }

    static Ingredient exact(ItemStack stack) {
        return Ingredient.fromValues(Stream.of(Ingredient.ItemValue.legacy(stack)));
    }

    /** Lista viva: um item que um mod registrar depois com o mesmo nome também vale. */
    private record OreValue(List<ItemStack> ores) implements Ingredient.Value {

        Ingredient toIngredient() {
            return Ingredient.fromValues(Stream.of(this));
        }

        @Override
        public List<ItemStack> getItems() {
            List<ItemStack> items = new ArrayList<>();
            for (ItemStack ore : ores) if (ore.getItemDamage() == Ingredient.ItemValue.ANY)
                items.add(ItemStacks.of(ore.getItem()));
            else items.add(ore.copy());
            return items;
        }

        @Override
        public boolean matches(ItemStack stack) {
            for (ItemStack ore : ores) if (ore.getItem() == stack.getItem()
                && (ore.getItemDamage() == Ingredient.ItemValue.ANY || ore.getItemDamage() == stack.getItemDamage()))
                return true;
            return false;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof OreValue v && v.ores == ores;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(ores);
        }
    }
}
