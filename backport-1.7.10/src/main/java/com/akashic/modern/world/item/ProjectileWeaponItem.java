package com.akashic.modern.world.item;

import java.util.List;
import java.util.function.Predicate;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldServer;

import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.entity.projectile.Projectile;

/** Arma de longe. {@code PlayerExt.getProjectile} acha a munição dela no inventário. */
public abstract class ProjectileWeaponItem extends ModernItem implements ProjectileWeapon {

    public static final Predicate<ItemStack> ARROW_ONLY = stack -> stack.getItem() == Items.arrow;

    public ProjectileWeaponItem(ItemProperties properties) {
        super(properties);
    }

    /** Lança a munição. O único que herda desta classe é o canhão de batata, que faz isso por conta própria. */
    protected void shoot(WorldServer level, EntityLivingBase shooter, InteractionHand hand, ItemStack weapon,
        List<ItemStack> projectiles, float velocity, float inaccuracy, boolean critical, EntityLivingBase target) {
        throw new UnsupportedOperationException(getClass() + " não lança munição");
    }

    protected abstract void shootProjectile(EntityLivingBase shooter, Projectile projectile, int index, float velocity,
        float inaccuracy, float angle, EntityLivingBase target);

    @Override
    public int getEnchantmentValue() {
        return 1;
    }
}
