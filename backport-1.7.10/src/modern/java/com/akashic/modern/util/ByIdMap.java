package com.akashic.modern.util;

import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

public final class ByIdMap {

    private ByIdMap() {}

    public enum OutOfBoundsStrategy {
        ZERO,
        WRAP,
        CLAMP
    }

    public static <T> IntFunction<T> continuous(ToIntFunction<T> id, T[] values, OutOfBoundsStrategy strategy) {
        T[] sorted = values.clone();
        for (T v : values) sorted[id.applyAsInt(v)] = v;
        int n = sorted.length;
        return i -> sorted[switch (strategy) {
            case ZERO -> i >= 0 && i < n ? i : 0;
            case WRAP -> Math.floorMod(i, n);
            case CLAMP -> Math.max(0, Math.min(n - 1, i));
        }];
    }
}
