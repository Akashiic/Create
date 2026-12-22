package com.akashic.modern.util.random;

import java.util.List;

/** Lista de coisas com peso. */
public record WeightedRandomList<E extends WeightedEntry>(List<E> unwrap) {

    public WeightedRandomList {
        unwrap = List.copyOf(unwrap);
    }
}
