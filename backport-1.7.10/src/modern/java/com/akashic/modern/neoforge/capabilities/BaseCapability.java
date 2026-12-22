package com.akashic.modern.neoforge.capabilities;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;

/** Algo que um bloco, item ou entidade oferece aos outros, como um inventário. */
public abstract sealed class BaseCapability<T, C> permits BlockCapability, ItemCapability, EntityCapability {

    private final ResourceLocation name;
    private final Class<T> typeClass;
    private final Class<C> contextClass;

    protected BaseCapability(ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
        this.name = name;
        this.typeClass = typeClass;
        this.contextClass = contextClass;
    }

    public final ResourceLocation name() {
        return name;
    }

    public final Class<T> typeClass() {
        return typeClass;
    }

    public final Class<C> contextClass() {
        return contextClass;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + name + "]";
    }

    /** Guarda as capacidades de um tipo: pedir de novo o mesmo nome devolve a mesma. */
    static final class Known<K extends BaseCapability<?, ?>> {

        @FunctionalInterface
        interface Factory<K> {

            K create(ResourceLocation name, Class<?> type, Class<?> context);
        }

        private final Map<ResourceLocation, K> byName = new ConcurrentHashMap<>();
        private final Factory<K> factory;

        Known(Factory<K> factory) {
            this.factory = factory;
        }

        K get(ResourceLocation name, Class<?> type, Class<?> context) {
            K found = byName.computeIfAbsent(name, n -> factory.create(n, type, context));
            if (found.typeClass() != type || found.contextClass() != context) throw new IllegalStateException(
                name + " já existe com outro tipo: " + found.typeClass() + ", " + found.contextClass());
            return found;
        }

        List<K> all() {
            return new ArrayList<>(byName.values());
        }
    }
}
