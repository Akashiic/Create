package com.akashic.modern.core;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Map;

import net.minecraft.item.ItemStack;

/** As listas de receitas dos blocos do Et Futurum Requiem. Sem o mod não há esses blocos, nem o que alimentar. */
public final class EtFuturumRecipes {

    private static final String PACKAGE = "ganymedes01.etfuturum.recipes.";

    private EtFuturumRecipes() {}

    /** Nulo sem o mod. */
    public static Furnace blastFurnace() {
        return Furnace.find("BlastFurnaceRecipes");
    }

    /** Nulo sem o mod. */
    public static Furnace smoker() {
        return Furnace.find("SmokerRecipes");
    }

    /** Ensina a bancada de ferraria. Os dados do item da base passam para o resultado. */
    public static void addSmithing(ItemStack base, ItemStack addition, ItemStack result) {
        try {
            Class<?> type = Class.forName(PACKAGE + "SmithingTableRecipes");
            Object table = type.getMethod("getInstance")
                .invoke(null);
            type.getMethod("addRecipe", ItemStack.class, Object.class, Object.class)
                .invoke(table, result, addition, base);
        } catch (ClassNotFoundException e) {
            // sem o mod
        } catch (ReflectiveOperationException e) {
            throw changed(e);
        }
    }

    private static IllegalStateException changed(ReflectiveOperationException e) {
        return new IllegalStateException("As receitas desta versão do Et Futurum Requiem mudaram de forma", e);
    }

    /** A lista do alto-forno ou a do defumador. */
    public static final class Furnace {

        /** As receitas só deste bloco. Ele também aceita, por conta própria, parte das da fornalha. */
        public final Map<ItemStack, ItemStack> recipes;
        private final Map<ItemStack, Float> experience;
        private final MethodHandle getResult;
        private final MethodHandle getExperience;
        private final MethodHandle clearCaches;

        @SuppressWarnings("unchecked")
        private Furnace(Class<?> type) throws ReflectiveOperationException {
            Object table = type.getMethod("smelting")
                .invoke(null);
            recipes = (Map<ItemStack, ItemStack>) type.getField("smeltingList")
                .get(table);
            experience = (Map<ItemStack, Float>) type.getField("experienceList")
                .get(table);
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            getResult = lookup
                .findVirtual(type, "getSmeltingResult", MethodType.methodType(ItemStack.class, ItemStack.class))
                .bindTo(table);
            getExperience = lookup
                .findVirtual(type, "getSmeltingExperience", MethodType.methodType(float.class, ItemStack.class))
                .bindTo(table);
            clearCaches = lookup.findVirtual(type, "clearLists", MethodType.methodType(void.class))
                .bindTo(table);
        }

        private static Furnace find(String name) {
            try {
                return new Furnace(Class.forName(PACKAGE + name));
            } catch (ClassNotFoundException e) {
                return null;
            } catch (ReflectiveOperationException e) {
                throw changed(e);
            }
        }

        /** O que sai deste bloco, ou nulo. */
        public ItemStack result(ItemStack input) {
            try {
                return (ItemStack) getResult.invokeExact(input);
            } catch (Throwable e) {
                throw new IllegalStateException(e);
            }
        }

        public float experience(ItemStack result) {
            try {
                return (float) getExperience.invokeExact(result);
            } catch (Throwable e) {
                throw new IllegalStateException(e);
            }
        }

        /** A experiência é do item que sai, não da receita: a que já existir para ele fica. */
        public void add(ItemStack input, ItemStack result, float xp) {
            if (experience(result) == 0) experience.put(result, xp);
            recipes.put(input, result);
            try {
                clearCaches.invokeExact();
            } catch (Throwable e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
