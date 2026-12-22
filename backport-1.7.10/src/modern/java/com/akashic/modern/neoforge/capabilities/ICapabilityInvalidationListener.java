package com.akashic.modern.neoforge.capabilities;

/** Avisado quando as capacidades de uma posição mudam. */
@FunctionalInterface
public interface ICapabilityInvalidationListener {

    /** @return {@code false} para não ser mais avisado */
    boolean onInvalidate();
}
