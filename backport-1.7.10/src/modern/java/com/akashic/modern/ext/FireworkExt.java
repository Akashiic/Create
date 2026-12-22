package com.akashic.modern.ext;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.world.entity.projectile.Projectile;

/** O fogo de artifício que pode ser atirado para qualquer lado. */
public interface FireworkExt extends Projectile {

    /** Cria um que segue reto na direção em que for atirado, em vez de acelerar para cima. */
    static EntityFireworkRocket shotAtAngle(World level, ItemStack stack, double x, double y, double z) {
        EntityFireworkRocket rocket = new EntityFireworkRocket(level, x, y, z, stack);
        ((FireworkExt) rocket).setShotAtAngle(true);
        return rocket;
    }

    default boolean isShotAtAngle() {
        throw new AssertionError();
    }

    default void setShotAtAngle(boolean value) {
        throw new AssertionError();
    }

    /** No 1.7.10 o foguete não lembra quem o soltou. */
    @Override
    default Entity getOwner() {
        return null;
    }

    @Override
    default void setOwner(Entity owner) {}
}
