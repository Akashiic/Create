package com.akashic.modern.ext;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.akashic.modern.world.phys.Vec3;

/** O que o comportamento de ejetor que atira guarda só para si no 1.7.10. O mixin responde. */
public interface ProjectileDispenseExt {

    /** Cria o projétil, ainda parado e fora do mundo. */
    default Entity asProjectile(World level, Vec3 pos) {
        throw new AssertionError();
    }

    default float uncertainty() {
        throw new AssertionError();
    }

    default float power() {
        throw new AssertionError();
    }
}
