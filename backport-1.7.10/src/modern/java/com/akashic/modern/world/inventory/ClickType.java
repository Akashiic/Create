package com.akashic.modern.world.inventory;

/** Tipo de clique em um menu. A ordem é a dos números que o 1.7.10 usa. */
public enum ClickType {

    PICKUP,
    QUICK_MOVE,
    SWAP,
    CLONE,
    THROW,
    QUICK_CRAFT,
    PICKUP_ALL;

    private static final ClickType[] VALUES = values();

    static ClickType byMode(int mode) {
        return mode >= 0 && mode < VALUES.length ? VALUES[mode] : null;
    }
}
