package com.akashic.modern.world.item;

import java.util.function.Predicate;

import net.minecraft.item.ItemStack;

/** Arma que gasta munição do inventário. */
public interface ProjectileWeapon {

    /** Munição aceita em qualquer lugar do inventário. */
    Predicate<ItemStack> getAllSupportedProjectiles();

    /** Munição aceita na outra mão. */
    default Predicate<ItemStack> getSupportedHeldProjectiles() {
        return getAllSupportedProjectiles();
    }

    int getDefaultProjectileRange();
}
