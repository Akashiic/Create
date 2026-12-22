package com.akashic.modern.world.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import net.minecraft.entity.EntityList;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.MappedRegistry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;

/**
 * Todos os tipos de entidade: os do port, os do jogo e os de outros mods, que são procurados no {@link EntityList}
 * quando alguém percorre o registro. Os números seguem a ordem alfabética, igual no cliente e no servidor.
 */
public final class EntityTypeRegistry extends MappedRegistry<EntityType<?>> {

    private int discovered = -1;
    private List<EntityType<?>> sorted;

    public EntityTypeRegistry() {
        super(Registries.ENTITY_TYPE);
        // As duas classes se carregam uma à outra, e só funciona começando por EntityType.
        EntityType.bootstrap();
        LegacyEntityTypes.vanilla()
            .forEach((name, type) -> super.add(new ResourceLocation(name), type));
    }

    /** Dá o nome a um tipo do port e o registra no FML, que é quem o faz aparecer no cliente. */
    @Override
    public synchronized void add(ResourceLocation name, EntityType<?> type) {
        super.add(name, type);
        sorted = null;
        if (type.isFromPort()) EntityRegistration.register(name, type);
    }

    static void addForeign(ResourceLocation name, EntityType<?> type) {
        EntityTypeRegistry registry = (EntityTypeRegistry) BuiltInRegistries.ENTITY_TYPE;
        synchronized (registry) {
            ResourceLocation free = name;
            for (int i = 2; registry.names().contains(free); i++)
                free = new ResourceLocation(name.getResourceDomain(), name.getResourcePath() + "_" + i);
            registry.add(free, type);
        }
    }

    private Set<ResourceLocation> names() {
        return super.keySet();
    }

    private synchronized void discover() {
        int size = EntityList.stringToClassMapping.size();
        if (size == discovered) return;
        discovered = size;
        LegacyEntityTypes.discover();
    }

    @Override
    public EntityType<?> get(ResourceLocation name) {
        EntityType<?> found = super.get(name);
        if (found != null) return found;
        discover();
        return super.get(name);
    }

    @Override
    public boolean containsKey(ResourceLocation name) {
        return get(name) != null;
    }

    @Override
    public Set<ResourceLocation> keySet() {
        discover();
        return super.keySet();
    }

    private synchronized List<EntityType<?>> sorted() {
        discover();
        if (sorted == null) {
            sorted = new ArrayList<>();
            super.iterator().forEachRemaining(sorted::add);
            sorted.sort(Comparator.comparing(t -> getKey(t).toString()));
        }
        return sorted;
    }

    @Override
    public int getId(EntityType<?> type) {
        return sorted().indexOf(type);
    }

    @Override
    public EntityType<?> byId(int id) {
        List<EntityType<?>> all = sorted();
        return id >= 0 && id < all.size() ? all.get(id) : null;
    }

    @Override
    public Iterator<EntityType<?>> iterator() {
        return List.copyOf(sorted())
            .iterator();
    }
}
