package com.akashic.modern.neoforge.capabilities;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Direction;

/** Capacidade de entidades, registrada pela classe exata delas. */
public final class EntityCapability<T, C> extends BaseCapability<T, C> {

    private static final Known<EntityCapability<?, ?>> KNOWN = new Known<>(EntityCapability::new);

    private final Map<Class<? extends Entity>, List<ICapabilityProvider<Entity, C, T>>> providers = new IdentityHashMap<>();
    private final List<ICapabilityProvider<Entity, C, T>> fallbacks = new ArrayList<>();

    @SuppressWarnings("unchecked")
    private EntityCapability(ResourceLocation name, Class<?> typeClass, Class<?> contextClass) {
        super(name, (Class<T>) typeClass, (Class<C>) contextClass);
    }

    @SuppressWarnings("unchecked")
    public static <T, C> EntityCapability<T, C> create(ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
        return (EntityCapability<T, C>) KNOWN.get(name, typeClass, contextClass);
    }

    public static <T> EntityCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass) {
        return create(name, typeClass, Void.class);
    }

    /** O contexto é o lado de onde se pergunta, ou {@code null} para a entidade inteira. */
    public static <T> EntityCapability<T, Direction> createSided(ResourceLocation name, Class<T> typeClass) {
        return create(name, typeClass, Direction.class);
    }

    public static List<EntityCapability<?, ?>> getAll() {
        return KNOWN.all();
    }

    void register(Class<? extends Entity> key, ICapabilityProvider<Entity, C, T> provider) {
        providers.computeIfAbsent(key, k -> new ArrayList<>())
            .add(provider);
    }

    /** Perguntado depois de todos os outros. É por aqui que entram os objetos do 1.7.10. */
    void registerFallback(ICapabilityProvider<Entity, C, T> provider) {
        fallbacks.add(provider);
    }

    boolean isRegistered(Class<? extends Entity> key) {
        return providers.containsKey(key);
    }

    public T getCapability(Entity entity, C context) {
        for (ICapabilityProvider<Entity, C, T> provider : providers.getOrDefault(entity.getClass(), List.of())) {
            T found = provider.getCapability(entity, context);
            if (found != null) return found;
        }
        for (ICapabilityProvider<Entity, C, T> provider : fallbacks) {
            T found = provider.getCapability(entity, context);
            if (found != null) return found;
        }
        return null;
    }
}
