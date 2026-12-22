package com.akashic.modern.client.particle;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/** Quadrado com um desenho da imagem de partículas ou de blocos. */
public abstract class TextureSheetParticle extends SingleQuadParticle {

    protected TextureAtlasSprite sprite;

    protected TextureSheetParticle(WorldClient level, double x, double y, double z) {
        super(level, x, y, z);
    }

    protected TextureSheetParticle(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed,
        double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    protected void setSprite(TextureAtlasSprite sprite) {
        this.sprite = sprite;
    }

    @Override
    protected float getU0() {
        return sprite.getU0();
    }

    @Override
    protected float getU1() {
        return sprite.getU1();
    }

    @Override
    protected float getV0() {
        return sprite.getV0();
    }

    @Override
    protected float getV1() {
        return sprite.getV1();
    }

    public void pickSprite(SpriteSet sprites) {
        setSprite(sprites.get(rand));
    }

    public void setSpriteFromAge(SpriteSet sprites) {
        if (!removed) setSprite(sprites.get(age, lifetime));
    }
}
