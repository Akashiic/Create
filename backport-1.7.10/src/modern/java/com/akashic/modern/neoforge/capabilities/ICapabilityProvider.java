package com.akashic.modern.neoforge.capabilities;

/** Acha a capacidade de um objeto. */
@FunctionalInterface
public interface ICapabilityProvider<O, C, T> {

    /** @return {@code null} se o objeto não oferece a capacidade neste contexto */
    T getCapability(O object, C context);
}
