package com.akashic.modern.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import net.minecraft.util.ResourceLocation;

/** Nomes antigos dos objetos de um registro. Um nome que ainda existe ganha do apelido igual a ele. */
public final class Aliases {

    private final Map<ResourceLocation, ResourceLocation> names = new ConcurrentHashMap<>();

    public void add(ResourceLocation from, ResourceLocation to) {
        for (ResourceLocation next = to; next != null; next = names.get(next)) if (next.equals(from))
            throw new IllegalArgumentException("O apelido " + from + " para " + to + " daria voltas sem fim");
        names.put(from, to);
    }

    /** Segue os apelidos até um nome registrado, ou devolve o último que achar. */
    public ResourceLocation resolve(ResourceLocation name, Predicate<ResourceLocation> registered) {
        while (!registered.test(name)) {
            ResourceLocation next = names.get(name);
            if (next == null) break;
            name = next;
        }
        return name;
    }
}
