package com.akashic.modern.core.particles;

import net.minecraft.world.World;

/** Quem põe as partículas na tela. Só o cliente tem uma implementação; no servidor puro nada acontece. */
@FunctionalInterface
public interface ParticleSpawner {

    /**
     * @param force         aparece de qualquer distância e com as partículas no mínimo
     * @param alwaysVisible com as partículas no mínimo, ainda aparece às vezes
     */
    void add(World level, ParticleOptions particle, boolean force, boolean alwaysVisible, double x, double y, double z,
        double xSpeed, double ySpeed, double zSpeed);

    static ParticleSpawner get() {
        return Holder.instance;
    }

    static void install(ParticleSpawner spawner) {
        Holder.instance = spawner;
    }

    final class Holder {

        private static volatile ParticleSpawner instance = (level, particle, force, alwaysVisible, x, y, z, xSpeed,
            ySpeed, zSpeed) -> {};

        private Holder() {}
    }
}
