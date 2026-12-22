package com.akashic.modern.neoforge.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Ocasião em que algo faz barulho, como encher um balde. Nomes iguais são sempre o mesmo objeto. */
public final class SoundAction {

    private static final Map<String, SoundAction> ACTIONS = new ConcurrentHashMap<>();

    private final String name;

    private SoundAction(String name) {
        this.name = name;
    }

    public static SoundAction get(String name) {
        return ACTIONS.computeIfAbsent(name, SoundAction::new);
    }

    public String name() {
        return name;
    }

    @Override
    public String toString() {
        return "SoundAction[" + name + "]";
    }
}
