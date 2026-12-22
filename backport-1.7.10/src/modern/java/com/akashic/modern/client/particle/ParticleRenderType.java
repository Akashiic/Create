package com.akashic.modern.client.particle;

import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.blaze3d.systems.RenderSystem;
import com.akashic.modern.blaze3d.vertex.BufferBuilder;
import com.akashic.modern.blaze3d.vertex.DefaultVertexFormat;
import com.akashic.modern.blaze3d.vertex.Tesselator;
import com.akashic.modern.blaze3d.vertex.VertexFormat;

/** Como um grupo de partículas é desenhado. As do mesmo tipo vão juntas numa chamada só. */
public interface ParticleRenderType {

    ParticleRenderType TERRAIN_SHEET = new Sheet("TERRAIN_SHEET", true, TextureMap.locationBlocksTexture);
    ParticleRenderType PARTICLE_SHEET_OPAQUE = new Sheet("PARTICLE_SHEET_OPAQUE", false, ParticleSprites.ATLAS);
    ParticleRenderType PARTICLE_SHEET_TRANSLUCENT = new Sheet("PARTICLE_SHEET_TRANSLUCENT", true, ParticleSprites.ATLAS);
    ParticleRenderType PARTICLE_SHEET_LIT = new Sheet("PARTICLE_SHEET_LIT", false, ParticleSprites.ATLAS);
    /** Os ícones de item do 1.7.10 ficam numa imagem separada da dos blocos. */
    ParticleRenderType ITEM_SHEET = new Sheet("ITEM_SHEET", true, TextureMap.locationItemsTexture);
    ParticleRenderType CUSTOM = new Sheet("CUSTOM", false, null);
    ParticleRenderType NO_RENDER = new ParticleRenderType() {

        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
            return null;
        }

        @Override
        public String toString() {
            return "NO_RENDER";
        }
    };

    /** @return onde as partículas se escrevem, ou {@code null} para não desenhar nenhuma */
    BufferBuilder begin(Tesselator tesselator, TextureManager textures);

    /** Desenho comum: uma imagem, com ou sem transparência. */
    final class Sheet implements ParticleRenderType {

        private final String name;
        private final boolean blend;
        private final ResourceLocation texture;

        private Sheet(String name, boolean blend, ResourceLocation texture) {
            this.name = name;
            this.blend = blend;
            this.texture = texture;
        }

        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
            RenderSystem.depthMask(true);
            if (blend) {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
            } else RenderSystem.disableBlend();
            if (texture != null) RenderSystem.setShaderTexture(0, texture);
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
