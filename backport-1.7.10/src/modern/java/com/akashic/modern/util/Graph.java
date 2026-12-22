package com.akashic.modern.util;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Grafo com direção, na ordem em que os nós entraram. A Guava do 1.7.10 ainda não tem um. */
public final class Graph<N> {

    private final Map<N, Set<N>> successors = new LinkedHashMap<>();

    public boolean addNode(N node) {
        if (successors.containsKey(node)) return false;
        successors.put(node, new LinkedHashSet<>());
        return true;
    }

    /** Liga dois nós, acrescentando os que faltarem. */
    public boolean putEdge(N from, N to) {
        if (from.equals(to)) throw new IllegalArgumentException("Nó ligado a si mesmo: " + from);
        addNode(from);
        addNode(to);
        return successors.get(from)
            .add(to);
    }

    public Set<N> nodes() {
        return Collections.unmodifiableSet(successors.keySet());
    }

    public Set<N> successors(N node) {
        Set<N> next = successors.get(node);
        if (next == null) throw new IllegalArgumentException("Nó fora do grafo: " + node);
        return Collections.unmodifiableSet(next);
    }
}
