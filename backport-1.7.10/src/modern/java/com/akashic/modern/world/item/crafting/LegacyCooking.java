package com.akashic.modern.world.item.crafting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import com.akashic.modern.core.EtFuturumRecipes;

/**
 * Uma lista de fornalha do 1.7.10. Ela é um mapa do item que entra para o que sai; o objeto que sai diz de qual receita
 * veio. É lida viva: o que um mod acrescenta ou tira vale na hora.
 */
final class LegacyCooking<T extends AbstractCookingRecipe> implements RecipeSource<SingleRecipeInput, T> {

    /** O bloco que cozinha. */
    private interface Furnace {

        /** As listas de onde ele tira receitas. */
        List<Map<ItemStack, ItemStack>> lists();

        /** O que ele faz com o item, ou nulo. */
        ItemStack result(ItemStack input);

        float experience(ItemStack result);

        boolean knows(ItemStack input);

        void add(ItemStack input, ItemStack result, float xp);
    }

    /** Tudo o que se sabe das listas num momento. */
    private record Snapshot<T extends AbstractCookingRecipe>(List<ItemStack> from, List<RecipeHolder<T>> holders,
        Map<ItemStack, RecipeHolder<T>> byResult, Map<ResourceLocation, RecipeHolder<T>> byName) {}

    private final Furnace furnace;
    private final String kind;
    private final int time;
    private final AbstractCookingRecipe.Factory<T> factory;
    private final Map<ItemStack, RecipeHolder<T>> own = new IdentityHashMap<>();
    private Snapshot<T> last;

    private LegacyCooking(Furnace furnace, String kind, int time, AbstractCookingRecipe.Factory<T> factory) {
        this.furnace = furnace;
        this.kind = kind;
        this.time = time;
        this.factory = factory;
    }

    static LegacyCooking<SmeltingRecipe> smelting() {
        return new LegacyCooking<>(new Vanilla(), "smelting", 200, SmeltingRecipe::new);
    }

    static LegacyCooking<BlastingRecipe> blasting() {
        EtFuturumRecipes.Furnace block = EtFuturumRecipes.blastFurnace();
        return new LegacyCooking<>(
            block == null ? new Missing(false) : new Fast(block),
            "blasting",
            100,
            BlastingRecipe::new);
    }

    static LegacyCooking<SmokingRecipe> smoking() {
        EtFuturumRecipes.Furnace block = EtFuturumRecipes.smoker();
        return new LegacyCooking<>(
            block == null ? new Missing(true) : new Fast(block),
            "smoking",
            100,
            SmokingRecipe::new);
    }

    /** Ensina uma receita dos arquivos ao bloco. O que ele já faz com um item não muda. */
    void add(RecipeHolder<T> holder) {
        T recipe = holder.value();
        // O mesmo objeto para todos os itens que servem: é por ele que se volta à receita.
        ItemStack result = recipe.getResultItem()
            .copy();
        for (ItemStack input : recipe.getIngredients()
            .get(0)
            .getItems()) {
            if (furnace.knows(input)) continue;
            ItemStack key = input.copy();
            if (!key.getHasSubtypes()) key.setItemDamage(Ingredient.ItemValue.ANY);
            furnace.add(key, result, recipe.getExperience());
            own.put(result, holder);
        }
    }

    @Override
    public List<RecipeHolder<T>> all() {
        return snapshot().holders;
    }

    @Override
    public Optional<RecipeHolder<T>> byName(ResourceLocation name) {
        return Optional.ofNullable(snapshot().byName.get(name));
    }

    @Override
    public Optional<RecipeHolder<T>> find(SingleRecipeInput input, World level) {
        if (input.isEmpty()) return Optional.empty();
        ItemStack result = furnace.result(input.item());
        if (result == null || result.isEmpty()) return Optional.empty();
        RecipeHolder<T> known = own.get(result);
        if (known == null && last != null) known = last.byResult.get(result);
        if (known == null) known = snapshot().byResult.get(result);
        // Um mod que calcula o resultado na hora não devolve o objeto da lista.
        return Optional.of(known != null ? known : wrap(new LegacyRecipes.Names(), result, List.of(input.item())));
    }

    private synchronized Snapshot<T> snapshot() {
        List<ItemStack> now = new ArrayList<>();
        for (Map<ItemStack, ItemStack> list : furnace.lists()) now.addAll(list.values());
        if (last != null && same(last.from, now)) return last;
        // As entradas de cada resultado. A lista do próprio bloco vem antes e pode esconder parte da outra.
        Map<ItemStack, List<ItemStack>> inputs = new IdentityHashMap<>();
        for (Map<ItemStack, ItemStack> list : furnace.lists()) for (Map.Entry<ItemStack, ItemStack> e : list.entrySet()) {
            ItemStack input = e.getKey();
            ItemStack output = e.getValue();
            if (input == null || input.isEmpty() || output == null || output.isEmpty()) continue;
            if (furnace.result(input) == output) inputs.computeIfAbsent(output, k -> new ArrayList<>())
                .add(input);
        }
        List<Map.Entry<ItemStack, List<ItemStack>>> sorted = new ArrayList<>(inputs.entrySet());
        // O mapa do jogo não tem ordem, e os nomes têm de ser os mesmos no cliente e no servidor.
        for (Map.Entry<ItemStack, List<ItemStack>> e : sorted) e.getValue()
            .sort(ORDER);
        sorted.sort(
            Comparator.comparing(
                e -> e.getValue()
                    .get(0),
                ORDER));
        List<RecipeHolder<T>> holders = new ArrayList<>(sorted.size());
        Map<ItemStack, RecipeHolder<T>> byResult = new IdentityHashMap<>();
        Map<ResourceLocation, RecipeHolder<T>> byName = new HashMap<>();
        LegacyRecipes.Names names = new LegacyRecipes.Names();
        for (Map.Entry<ItemStack, List<ItemStack>> e : sorted) {
            RecipeHolder<T> holder = own.get(e.getKey());
            if (holder == null) holder = wrap(names, e.getKey(), e.getValue());
            holders.add(holder);
            byResult.put(e.getKey(), holder);
            byName.putIfAbsent(holder.id(), holder);
        }
        return last = new Snapshot<>(now, List.copyOf(holders), byResult, byName);
    }

    private static final Comparator<ItemStack> ORDER = Comparator
        .<ItemStack, String>comparing(s -> String.valueOf(Item.itemRegistry.getNameForObject(s.getItem())))
        .thenComparingInt(ItemStack::getItemDamage);

    private static boolean same(List<ItemStack> a, List<ItemStack> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (a.get(i) != b.get(i)) return false;
        return true;
    }

    private RecipeHolder<T> wrap(LegacyRecipes.Names names, ItemStack result, Collection<ItemStack> inputs) {
        Ingredient ingredient = Ingredient.fromValues(
            inputs.stream()
                .map(Ingredient.ItemValue::legacy));
        return new RecipeHolder<>(
            names.of(
                kind,
                inputs.iterator()
                    .next()),
            factory.create("", CookingBookCategory.MISC, ingredient, result, furnace.experience(result), time));
    }

    private static final class Vanilla implements Furnace {

        private final FurnaceRecipes table = FurnaceRecipes.smelting();

        @Override
        @SuppressWarnings("unchecked")
        public List<Map<ItemStack, ItemStack>> lists() {
            return List.of(table.getSmeltingList());
        }

        @Override
        public ItemStack result(ItemStack input) {
            return table.getSmeltingResult(input);
        }

        @Override
        public float experience(ItemStack result) {
            return table.func_151398_b(result);
        }

        @Override
        public boolean knows(ItemStack input) {
            return result(input) != null;
        }

        /**
         * A experiência é do item que sai, não da receita, e a lista não tem ordem: outra para o mesmo item faria a
         * do jogo mudar ao acaso.
         */
        @Override
        public void add(ItemStack input, ItemStack result, float xp) {
            if (experience(result) == 0) table.func_151394_a(input, result, xp);
            else lists().get(0)
                .put(input, result);
        }
    }

    /** Alto-forno ou defumador do Et Futurum. */
    private record Fast(EtFuturumRecipes.Furnace block) implements Furnace {

        @Override
        public List<Map<ItemStack, ItemStack>> lists() {
            return List.of(block.recipes, new Vanilla().lists().get(0));
        }

        @Override
        public ItemStack result(ItemStack input) {
            return block.result(input);
        }

        @Override
        public float experience(ItemStack result) {
            return block.experience(result);
        }

        /** O que ele aproveita da fornalha é um palpite pelo nome do item; o arquivo sabe mais. */
        @Override
        public boolean knows(ItemStack input) {
            return block.recipes.containsKey(input);
        }

        @Override
        public void add(ItemStack input, ItemStack result, float xp) {
            block.add(input, result, xp);
        }
    }

    /** Sem o bloco no jogo as máquinas ainda precisam das receitas dele. */
    private static final class Missing implements Furnace {

        private final boolean food;
        private final Map<ItemStack, ItemStack> recipes = new IdentityHashMap<>();
        private final Vanilla smelting = new Vanilla();

        /** @param food se aproveita da fornalha o que é comida, como o defumador */
        Missing(boolean food) {
            this.food = food;
        }

        @Override
        public List<Map<ItemStack, ItemStack>> lists() {
            return food ? List.of(
                recipes,
                smelting.lists()
                    .get(0))
                : List.of(recipes);
        }

        private ItemStack listed(ItemStack input) {
            for (Map.Entry<ItemStack, ItemStack> e : recipes.entrySet()) if (e.getKey()
                .getItem() == input.getItem()
                && (e.getKey()
                    .getItemDamage() == Ingredient.ItemValue.ANY
                    || e.getKey()
                        .getItemDamage() == input.getItemDamage()))
                return e.getValue();
            return null;
        }

        @Override
        public ItemStack result(ItemStack input) {
            ItemStack listed = listed(input);
            if (listed != null || !food) return listed;
            ItemStack cooked = smelting.result(input);
            return cooked != null && cooked.getItem() instanceof ItemFood f && f.func_150905_g(cooked) > 0 ? cooked : null;
        }

        @Override
        public float experience(ItemStack result) {
            return smelting.experience(result);
        }

        @Override
        public boolean knows(ItemStack input) {
            return listed(input) != null;
        }

        @Override
        public void add(ItemStack input, ItemStack result, float xp) {
            recipes.put(input, result);
        }
    }
}
