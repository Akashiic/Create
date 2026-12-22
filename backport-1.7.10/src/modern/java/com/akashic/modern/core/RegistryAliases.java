package com.akashic.modern.core;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

import net.minecraft.util.ResourceLocation;

/** Nomes antigos de um registro. */
public final class RegistryAliases {

    private final Map<ResourceLocation, ResourceLocation> aliases = new HashMap<>();

    public synchronized void add(ResourceLocation from, ResourceLocation to) {
        if (from.equals(resolve(to, n -> false)))
            throw new IllegalStateException("O nome " + from + " levaria a ele mesmo");
        ResourceLocation other = aliases.putIfAbsent(from, to);
        if (other != null && !other.equals(to))
            throw new IllegalStateException("O nome " + from + " já leva a " + other);
    }

    /** @param registered diz se um nome existe no registro, e nesse caso ele não é trocado */
    public synchronized ResourceLocation resolve(ResourceLocation name, Predicate<ResourceLocation> registered) {
        while (!registered.test(name)) {
            ResourceLocation next = aliases.get(name);
            if (next == null) return name;
            name = next;
        }
        return name;
    }
}
