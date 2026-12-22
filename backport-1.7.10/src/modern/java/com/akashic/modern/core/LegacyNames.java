package com.akashic.modern.core;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.util.RegistryNamespaced;
import net.minecraft.util.ResourceLocation;

/**
 * Acha um bloco ou item pelo nome como {@link ResourceLocation} o escreve. Ela passa o nome do mod para minúsculas, e o
 * registro do 1.7.10 guarda como o mod o escreveu: {@code Thaumcraft:ItemShard} não é achado como
 * {@code thaumcraft:ItemShard}.
 */
public final class LegacyNames {

    /** Nome com o mod em minúsculas -> nome no registro, só dos que mudam. */
    private record Mixed(int size, Map<String, String> names) {}

    private static final Map<RegistryNamespaced, Mixed> KNOWN = new IdentityHashMap<>();

    private LegacyNames() {}

    /** O nome no registro, ou {@code null} se ninguém registrou. */
    public static String find(RegistryNamespaced registry, String name) {
        if (registry.containsKey(name)) return name;
        return name.startsWith("minecraft:") ? null : mixed(registry).get(name);
    }

    private static synchronized Map<String, String> mixed(RegistryNamespaced registry) {
        int size = registry.getKeys()
            .size();
        Mixed known = KNOWN.get(registry);
        if (known == null || known.size != size) {
            Map<String, String> names = new HashMap<>();
            for (Object key : registry.getKeys()) {
                String real = (String) key;
                String lower = new ResourceLocation(real).toString();
                if (!lower.equals(real)) names.put(lower, real);
            }
            KNOWN.put(registry, known = new Mixed(size, names));
        }
        return known.names;
    }
}
