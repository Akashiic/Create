package com.akashic.modern.neoforge.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Coisa que um item sabe fazer, como raspar um bloco. Só existe um objeto para cada nome. */
public final class ItemAbility {

    private static final Map<String, ItemAbility> ALL = new ConcurrentHashMap<>();

    private final String name;

    private ItemAbility(String name) {
        this.name = name;
    }

    public static ItemAbility get(String name) {
        return ALL.computeIfAbsent(name, ItemAbility::new);
    }

    public String name() {
        return name;
    }

    @Override
    public String toString() {
        return "ItemAbility[" + name + "]";
    }
}
