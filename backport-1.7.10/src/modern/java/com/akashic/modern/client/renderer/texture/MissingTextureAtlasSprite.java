package com.akashic.modern.client.renderer.texture;

import net.minecraft.util.ResourceLocation;

/** O nome da textura roxa e preta. */
public final class MissingTextureAtlasSprite {

    private static final ResourceLocation LOCATION = new ResourceLocation("missingno");

    private MissingTextureAtlasSprite() {}

    public static ResourceLocation getLocation() {
        return LOCATION;
    }
}
