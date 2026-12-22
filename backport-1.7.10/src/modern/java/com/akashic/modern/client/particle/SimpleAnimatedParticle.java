package com.akashic.modern.client.particle;

import net.minecraft.client.multiplayer.WorldClient;

import com.akashic.modern.client.renderer.LightTexture;

/** Partícula que brilha, passa pelos desenhos com a idade e some aos poucos na segunda metade da vida. */
public class SimpleAnimatedParticle extends TextureSheetParticle {

    protected final SpriteSet sprites;
    private float fadeR;
    private float fadeG;
    private float fadeB;
    private boolean hasFade;

    protected SimpleAnimatedParticle(WorldClient level, double x, double y, double z, SpriteSet sprites,
        float gravity) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.gravity = gravity;
        friction = 0.91F;
    }

    public void setColor(int rgb) {
        setColor((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
    }

    /** A cor para a qual vai enquanto some. */
    public void setFadeColor(int rgb) {
        fadeR = (rgb >> 16 & 255) / 255F;
        fadeG = (rgb >> 8 & 255) / 255F;
        fadeB = (rgb & 255) / 255F;
        hasFade = true;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        setSpriteFromAge(sprites);
        int half = lifetime / 2;
        if (age <= half) return;
        setAlpha(1 - (float) (age - half) / lifetime);
        if (!hasFade) return;
        rCol += (fadeR - rCol) * 0.2F;
        gCol += (fadeG - gCol) * 0.2F;
        bCol += (fadeB - bCol) * 0.2F;
    }

    @Override
    public int getLightColor(float partialTicks) {
        return LightTexture.FULL_BRIGHT;
    }
}
