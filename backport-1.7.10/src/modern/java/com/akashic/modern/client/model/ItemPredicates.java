package com.akashic.modern.client.model;

import java.util.HashMap;
import java.util.Map;
import java.util.function.ToDoubleFunction;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Valores que as "overrides" dos modelos de item podem consultar. */
public final class ItemPredicates {

    private static final Map<String, ToDoubleFunction<ItemStack>> REGISTERED = new HashMap<>();

    private ItemPredicates() {}

    public static void register(String name, ToDoubleFunction<ItemStack> value) {
        REGISTERED.put(ModelIds.normalize(name), value);
    }

    /** Forma do jogo moderno. O 1.7.10 não diz ao modelo o mundo nem quem segura o item. */
    public static void register(Item item, ResourceLocation id, Property value) {
        register(id.toString(), stack -> stack.getItem() == item ? value.call(stack, null, null, 0) : Double.NEGATIVE_INFINITY);
    }

    @FunctionalInterface
    public interface Property {

        float call(ItemStack stack, WorldClient level, EntityLivingBase entity, int seed);
    }

    static double get(String name, ItemStack stack) {
        ToDoubleFunction<ItemStack> f = REGISTERED.get(ModelIds.normalize(name));
        return f == null ? Double.NEGATIVE_INFINITY : f.applyAsDouble(stack);
    }
}
