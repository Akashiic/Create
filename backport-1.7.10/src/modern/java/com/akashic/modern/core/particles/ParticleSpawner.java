package com.akashic.modern.core.particles;

import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** Quem põe as partículas na tela e as manda pela rede. O cliente e a rede do port registram a implementação. */
public interface ParticleSpawner {

    void add(World level, ParticleOptions particle, boolean force, double x, double y, double z, double vx, double vy,
        double vz);

    int send(WorldServer level, ParticleOptions particle, double x, double y, double z, int count, double dx, double dy,
        double dz, double speed);

    static ParticleSpawner get() {
        return Holder.instance;
    }

    static void install(ParticleSpawner spawner) {
        Holder.instance = spawner;
    }

    final class Holder {

        private static volatile ParticleSpawner instance = new ParticleSpawner() {

            @Override
            public void add(World level, ParticleOptions particle, boolean force, double x, double y, double z,
                double vx, double vy, double vz) {}

            @Override
            public int send(WorldServer level, ParticleOptions particle, double x, double y, double z, int count,
                double dx, double dy, double dz, double speed) {
                return 0;
            }
        };

        private Holder() {}
    }
}
