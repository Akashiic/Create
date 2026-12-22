package com.akashic.modern.client.particle;

import net.minecraft.client.multiplayer.WorldClient;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.Camera;

/** Partícula que não aparece; serve para soltar outras. */
public abstract class NoRenderParticle extends Particle {

    protected NoRenderParticle(WorldClient level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Override
    public final void render(VertexConsumer buffer, Camera camera, float partialTicks) {}

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.NO_RENDER;
    }
}
