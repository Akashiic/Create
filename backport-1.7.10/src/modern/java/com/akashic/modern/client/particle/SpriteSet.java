package com.akashic.modern.client.particle;

import java.util.Random;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/** Os desenhos de uma partícula. */
public interface SpriteSet {

    /** O desenho que cabe à idade dada. */
    TextureAtlasSprite get(int age, int lifetime);

    TextureAtlasSprite get(Random random);
}
