package com.akashic.modern.ext;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

/** Métodos do jogo moderno acrescentados a {@link TextureAtlasSprite}. As coordenadas vão de 0 a 1. */
public interface TextureAtlasSpriteExt {

    private TextureAtlasSprite sprite() {
        return (TextureAtlasSprite) this;
    }

    /** A textura em que este pedaço está. */
    default ResourceLocation atlasLocation() {
        return TextureMap.locationBlocksTexture;
    }

    default float getU0() {
        return sprite().getMinU();
    }

    default float getU1() {
        return sprite().getMaxU();
    }

    default float getV0() {
        return sprite().getMinV();
    }

    default float getV1() {
        return sprite().getMaxV();
    }

    /** Quanto encolher uma face, na medida do atlas, para ela não pegar um pedaço da textura vizinha. */
    default float uvShrinkRatio() {
        float width = sprite().getIconWidth() / (getU1() - getU0());
        float height = sprite().getIconHeight() / (getV1() - getV0());
        return 4 / Math.max(width, height);
    }

    default float getU(float u) {
        return getU0() + (getU1() - getU0()) * u;
    }

    default float getV(float v) {
        return getV0() + (getV1() - getV0()) * v;
    }
}
