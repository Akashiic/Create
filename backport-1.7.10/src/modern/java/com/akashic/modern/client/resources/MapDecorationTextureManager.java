package com.akashic.modern.client.resources;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.world.level.saveddata.maps.MapDecoration;

/**
 * Texturas dos ícones de mapa. No jogo moderno elas ficam num atlas só delas; aqui cada ícone usa o próprio arquivo, em
 * {@code textures/map/decorations}.
 */
public final class MapDecorationTextureManager {

    public static final MapDecorationTextureManager INSTANCE = new MapDecorationTextureManager();

    private final Map<ResourceLocation, TextureAtlasSprite> sprites = new HashMap<>();

    private MapDecorationTextureManager() {}

    public TextureAtlasSprite get(MapDecoration decoration) {
        return sprites.computeIfAbsent(
            decoration.type()
                .value()
                .assetId(),
            Whole::new);
    }

    /** Um arquivo inteiro visto como se fosse um pedaço de um atlas. */
    private static final class Whole extends TextureAtlasSprite {

        private final ResourceLocation file;

        Whole(ResourceLocation id) {
            super(id.toString());
            file = new ResourceLocation(
                id.getResourceDomain(),
                "textures/map/decorations/" + id.getResourcePath() + ".png");
        }

        @Override
        public ResourceLocation atlasLocation() {
            return file;
        }

        @Override
        public float getMinU() {
            return 0;
        }

        @Override
        public float getMaxU() {
            return 1;
        }

        @Override
        public float getMinV() {
            return 0;
        }

        @Override
        public float getMaxV() {
            return 1;
        }
    }
}
