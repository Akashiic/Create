package com.akashic.modern.world.item;

import net.minecraft.item.EnumAction;

/** Animação do braço durante o uso de um item. O 1.7.10 só tem as cinco primeiras. */
public enum UseAnim {

    NONE(EnumAction.none),
    EAT(EnumAction.eat),
    DRINK(EnumAction.drink),
    BLOCK(EnumAction.block),
    BOW(EnumAction.bow),
    SPEAR(EnumAction.none),
    CROSSBOW(EnumAction.none),
    SPYGLASS(EnumAction.none),
    TOOT_HORN(EnumAction.none),
    BRUSH(EnumAction.none),
    CUSTOM(EnumAction.none);

    private final EnumAction legacy;

    UseAnim(EnumAction legacy) {
        this.legacy = legacy;
    }

    public EnumAction toLegacy() {
        return legacy;
    }
}
