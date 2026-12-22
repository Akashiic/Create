package com.akashic.modern.ext;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.world.entity.projectile.Projectile;

/** O foguete que pode ser atirado numa direção, e não só para cima, como o do jogo moderno. Quem responde é o mixin. */
public interface FireworkRocketExt extends Projectile {

    /** Um foguete que segue reto na direção em que for lançado, sem acelerar nem subir sozinho. */
    static EntityFireworkRocket angled(World level, ItemStack stack, double x, double y, double z) {
        EntityFireworkRocket rocket = new EntityFireworkRocket(level, x, y, z, stack);
        rocket.setShotAtAngle();
        return rocket;
    }

    default void setShotAtAngle() {
        throw new AssertionError("mixin");
    }

    default boolean isShotAtAngle() {
        throw new AssertionError("mixin");
    }

    @Override
    default Entity getOwner() {
        return null;
    }

    @Override
    default void setOwner(Entity owner) {}
}
