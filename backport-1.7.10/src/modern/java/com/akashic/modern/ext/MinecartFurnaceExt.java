package com.akashic.modern.ext;

/** O combustível do carrinho com fornalha, que no jogo é privado. */
public interface MinecartFurnaceExt extends MinecartExt {

    /** Em ticks. */
    default int create$getFuel() {
        throw new AssertionError();
    }

    default void create$setFuel(int ticks) {
        throw new AssertionError();
    }
}
