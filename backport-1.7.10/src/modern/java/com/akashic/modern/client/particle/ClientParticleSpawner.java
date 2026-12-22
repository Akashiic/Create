package com.akashic.modern.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

import com.akashic.modern.client.Camera;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticleSpawner;
import com.akashic.modern.world.phys.Vec3;

/** Cria as partículas pedidas ao mundo, respeitando a opção de partículas do jogador. */
public final class ClientParticleSpawner implements ParticleSpawner {

    private static final int DECREASED = 1;
    private static final int MINIMAL = 2;
    private static final double RANGE_SQUARED = 32 * 32;

    @Override
    public void add(World level, ParticleOptions particle, boolean force, boolean alwaysVisible, double x, double y,
        double z, double xSpeed, double ySpeed, double zSpeed) {
        Minecraft mc = Minecraft.getMinecraft();
        // O servidor de um jogador também chama isto, da outra ponta, e lá não há o que mostrar.
        if (level != mc.theWorld || mc.renderViewEntity == null) return;
        int setting = setting(level, alwaysVisible);
        if (!force && !particle.getType()
            .getOverrideLimiter()) {
            if (setting == MINIMAL) return;
            if (Camera.main()
                .getPosition()
                .distanceToSqr(new Vec3(x, y, z)) > RANGE_SQUARED) return;
        }
        ParticleEngine.INSTANCE.createParticle(particle, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    /** Com menos partículas, uma em cada três não aparece. */
    private static int setting(World level, boolean alwaysVisible) {
        int setting = Minecraft.getMinecraft().gameSettings.particleSetting;
        if (alwaysVisible && setting == MINIMAL && level.rand.nextInt(10) == 0) setting = DECREASED;
        if (setting == DECREASED && level.rand.nextInt(3) == 0) setting = MINIMAL;
        return setting;
    }
}
