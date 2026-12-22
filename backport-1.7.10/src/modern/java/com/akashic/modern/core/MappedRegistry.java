package com.akashic.modern.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.resources.ResourceKey;

/**
 * Registro que existe só no port. Os números seguem a ordem de registro, que é a mesma no cliente e no servidor; em
 * disco grave sempre o nome.
 */
public class MappedRegistry<T> implements Registry<T> {

    private final ResourceKey<? extends Registry<T>> key;
    private final Map<ResourceLocation, T> byName = new LinkedHashMap<>();
    private final Map<T, ResourceLocation> names = new IdentityHashMap<>();
    private final Map<T, Integer> ids = new IdentityHashMap<>();
    private final List<T> values = new ArrayList<>();
    private final RegistryAliases aliases = new RegistryAliases();

    public MappedRegistry(ResourceKey<? extends Registry<T>> key) {
        this.key = key;
    }

    @Override
    public ResourceKey<? extends Registry<T>> key() {
        return key;
    }

    @Override
    public synchronized void add(ResourceLocation name, T value) {
        if (byName.putIfAbsent(name, value) != null)
            throw new IllegalStateException("Nome repetido em " + key.location() + ": " + name);
        names.put(value, name);
        ids.put(value, values.size());
        values.add(value);
    }

    @Override
    public ResourceLocation getKey(T value) {
        return names.get(value);
    }

    @Override
    public T get(ResourceLocation name) {
        return byName.get(aliases.resolve(name, byName::containsKey));
    }

    @Override
    public boolean containsKey(ResourceLocation name) {
        return byName.containsKey(aliases.resolve(name, byName::containsKey));
    }

    @Override
    public int getId(T value) {
        return ids.getOrDefault(value, -1);
    }

    @Override
    public T byId(int id) {
        return id >= 0 && id < values.size() ? values.get(id) : null;
    }

    @Override
    public Set<ResourceLocation> keySet() {
        return Collections.unmodifiableSet(byName.keySet());
    }

    @Override
    public Iterator<T> iterator() {
        return Collections.unmodifiableList(values)
            .iterator();
    }

    @Override
    public void addAlias(ResourceLocation from, ResourceLocation to) {
        aliases.add(from, to);
    }
}
