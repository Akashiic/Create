package com.akashic.modern.world.item;

/** Modo da dica do item. */
@FunctionalInterface
public interface TooltipFlag {

    TooltipFlag NORMAL = () -> false;
    TooltipFlag ADVANCED = () -> true;

    boolean isAdvanced();

    default boolean isCreative() {
        return false;
    }
}
