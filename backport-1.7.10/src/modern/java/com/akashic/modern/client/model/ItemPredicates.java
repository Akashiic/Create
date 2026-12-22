package com.akashic.modern.client.model;

import java.util.HashMap;
import java.util.Map;
import java.util.function.ToDoubleFunction;

import net.minecraft.item.ItemStack;

/** Valores que as "overrides" dos modelos de item podem consultar. */
public final class ItemPredicates {

    private static final Map<String, ToDoubleFunction<ItemStack>> REGISTERED = new HashMap<>();

    private ItemPredicates() {}

    public static void register(String name, ToDoubleFunction<ItemStack> value) {
        REGISTERED.put(ModelIds.normalize(name), value);
    }

    static double get(String name, ItemStack stack) {
        ToDoubleFunction<ItemStack> f = REGISTERED.get(ModelIds.normalize(name));
        return f == null ? Double.NEGATIVE_INFINITY : f.applyAsDouble(stack);
    }
}
