package com.akashic.modern.world.level.block;

/** Marca, durante o sorteio de tiques do mundo, que {@code updateTick} veio de um tique aleatório. */
public final class RandomTicks {

    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);

    private RandomTicks() {}

    public static boolean active() {
        return ACTIVE.get();
    }

    public static void set(boolean active) {
        ACTIVE.set(active);
    }
}
