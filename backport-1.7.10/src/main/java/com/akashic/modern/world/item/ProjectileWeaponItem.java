package com.akashic.modern.world.item;

import java.util.function.Predicate;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/** Arma de longe. {@code PlayerExt.getProjectile} acha a munição dela no inventário. */
public abstract class ProjectileWeaponItem extends ModernItem implements ProjectileWeapon {

    public static final Predicate<ItemStack> ARROW_ONLY = stack -> stack.getItem() == Items.arrow;

    public ProjectileWeaponItem(ItemProperties properties) {
        super(properties);
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }
}
