package com.akashic.modern.world.item.alchemy;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.common.brewing.IBrewingRecipe;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.crafting.Ingredient;

/**
 * As receitas do suporte de poções. O 1.7.10 não tem uma lista delas: cada ingrediente mexe nos bits do dano da garrafa.
 * A lista sai de fazer essa conta com cada poção e cada ingrediente instalado, e por isso bate com o que o suporte de
 * poções deste mundo faz, inclusive com ingredientes de outros mods.
 */
public final class PotionBrewing {

    /** De uma poção, ou de um tipo de garrafa, para outro. */
    public record Mix<T> (Holder<T> from, Ingredient ingredient, Holder<T> to) {}

    /** Bits do dano que podem separar os subtipos de um item. */
    private static final int SUBTYPES = 16;
    /** Dano de uma poção de beber que aceita pólvora. */
    private static final int SAMPLE = 8194;

    private static PotionBrewing instance;

    private final List<Mix<Potion>> potionMixes = new ArrayList<>();
    private final List<Mix<Item>> containerMixes = new ArrayList<>();

    private PotionBrewing() {
        Potions.bootstrap();
        // Em ordem de nome, para que as receitas saiam iguais no servidor e no cliente.
        for (Object name : new TreeSet<Object>(Item.itemRegistry.getKeys())) {
            Item item = (Item) Item.itemRegistry.getObject(name);
            for (Map.Entry<String, Ingredient> e : ingredients(item).entrySet()) add(e.getKey(), e.getValue());
        }
        // O bafo do dragão é do Et Futurum, que trata dele direto no suporte de poções.
        ItemStack breath = ItemStacks.of(Flattening.itemHandle("dragon_breath"));
        if (!breath.isEmpty() && isContainer(ItemStacks.of(Items.LINGERING_POTION)))
            containerMixes.add(mix(Items.SPLASH_POTION, Ingredient.of(breath), Items.LINGERING_POTION));
    }

    /** Só chame depois que todos os mods registraram os itens deles. */
    public static synchronized PotionBrewing get() {
        if (instance == null) instance = new PotionBrewing();
        return instance;
    }

    /** O que cada subtipo do item faz com uma poção, na notação do 1.7.10. Vazio se ele não é ingrediente. */
    private static Map<String, Ingredient> ingredients(Item item) {
        Map<String, List<ItemStack>> found = new LinkedHashMap<>();
        int subtypes = item.getHasSubtypes() ? SUBTYPES : 1;
        for (int damage = 0; damage < subtypes; damage++) {
            ItemStack stack = new ItemStack(item, 1, damage);
            if (item.isPotionIngredient(stack)) found.computeIfAbsent(item.getPotionEffect(stack), k -> new ArrayList<>())
                .add(stack);
        }
        Map<String, Ingredient> result = new LinkedHashMap<>();
        found.forEach(
            (effect, stacks) -> result.put(
                effect,
                stacks.size() == subtypes ? Ingredient.of(item) : Ingredient.of(stacks.toArray(ItemStack[]::new))));
        return result;
    }

    private void add(String effect, Ingredient ingredient) {
        if (ItemPotion.isSplash(PotionHelper.applyIngredient(SAMPLE, effect))) {
            containerMixes.add(mix(Items.POTION, ingredient, Items.SPLASH_POTION));
            return;
        }
        for (Potion from : BuiltInRegistries.POTION) {
            Holder<Potion> holder = BuiltInRegistries.POTION.wrapAsHolder(from);
            int before = from.damage();
            int after = PotionHelper.applyIngredient(before, effect);
            if (accepts(before, after)) PotionItems.named(after)
                .filter(to -> to.value() != from)
                .ifPresent(to -> potionMixes.add(new Mix<>(holder, ingredient, to)));
        }
    }

    /** Se o suporte de poções troca uma garrafa pela outra, pela mesma regra dele. */
    private static boolean accepts(int before, int after) {
        if (before == after) return false;
        List<PotionEffect> old = Potion.effectsOf(before);
        List<PotionEffect> now = Potion.effectsOf(after);
        // Sem efeito novo, só a garrafa de água vira outra coisa.
        return now.isEmpty() ? before == 0 : !now.equals(old);
    }

    private static Mix<Item> mix(Item from, Ingredient ingredient, Item to) {
        return new Mix<>(Holder.direct(from), ingredient, Holder.direct(to));
    }

    public List<Mix<Potion>> getPotionMixes() {
        return potionMixes;
    }

    public List<Mix<Item>> getContainerMixes() {
        return containerMixes;
    }

    /** Receitas que mods acrescentam por fora das contas do jogo. O Forge do 1.7.10 não tem onde registrar nenhuma. */
    public List<IBrewingRecipe> getRecipes() {
        return List.of();
    }

    public boolean isContainer(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemPotion;
    }
}
