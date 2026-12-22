package com.akashic.modern.neoforge.capabilities;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Capacidade de itens. */
public final class ItemCapability<T, C> extends BaseCapability<T, C> {

    private static final Known<ItemCapability<?, ?>> KNOWN = new Known<>(ItemCapability::new);

    private final Map<Item, List<ICapabilityProvider<ItemStack, C, T>>> providers = new IdentityHashMap<>();
    private final List<ICapabilityProvider<ItemStack, C, T>> fallbacks = new ArrayList<>();

    @SuppressWarnings("unchecked")
    private ItemCapability(ResourceLocation name, Class<?> typeClass, Class<?> contextClass) {
        super(name, (Class<T>) typeClass, (Class<C>) contextClass);
    }

    @SuppressWarnings("unchecked")
    public static <T, C> ItemCapability<T, C> create(ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
        return (ItemCapability<T, C>) KNOWN.get(name, typeClass, contextClass);
    }

    public static <T> ItemCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass) {
        return create(name, typeClass, Void.class);
    }

    public static List<ItemCapability<?, ?>> getAll() {
        return KNOWN.all();
    }

    void register(Item key, ICapabilityProvider<ItemStack, C, T> provider) {
        providers.computeIfAbsent(key, k -> new ArrayList<>())
            .add(provider);
    }

    /** Perguntado depois de todos os outros. É por aqui que entram os objetos do 1.7.10. */
    void registerFallback(ICapabilityProvider<ItemStack, C, T> provider) {
        fallbacks.add(provider);
    }

    boolean isRegistered(Item key) {
        return providers.containsKey(key);
    }

    public T getCapability(ItemStack stack, C context) {
        if (stack.isEmpty()) return null;
        for (ICapabilityProvider<ItemStack, C, T> provider : providers.getOrDefault(stack.getItem(), List.of())) {
            T found = provider.getCapability(stack, context);
            if (found != null) return found;
        }
        for (ICapabilityProvider<ItemStack, C, T> provider : fallbacks) {
            T found = provider.getCapability(stack, context);
            if (found != null) return found;
        }
        return null;
    }
}
