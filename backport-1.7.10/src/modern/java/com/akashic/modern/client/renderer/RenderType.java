package com.akashic.modern.client.renderer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/**
 * Conjunto de estados do OpenGL usado por um grupo de vértices. Assume o estado em que o 1.7.10 desenha entidades de
 * bloco e volta a ele no fim.
 */
public final class RenderType {

    private static final RenderType SOLID = builder("solid").cutout(0)
        .build();
    private static final RenderType CUTOUT_MIPPED = builder("cutout_mipped").cutout(0.5F)
        .build();
    private static final RenderType CUTOUT = builder("cutout").cutout(0.1F)
        .build();
    private static final RenderType TRANSLUCENT = builder("translucent").translucent()
        .build();
    private static final RenderType LINES = builder("lines").mode(GL11.GL_LINES)
        .noTexture()
        .translucent()
        .noCull()
        .fullBright()
        .build();
    private static final List<RenderType> CHUNK_LAYERS = List.of(SOLID, CUTOUT_MIPPED, CUTOUT, TRANSLUCENT);
    private static final Map<String, RenderType> BY_TEXTURE = new HashMap<>();

    private final String name;
    private final ResourceLocation texture;
    private final int mode;
    private final boolean translucent;
    private final boolean additive;
    private final boolean cull;
    private final boolean light;
    private final boolean diffuse;
    private final boolean depthWrite;
    private final boolean depthTest;
    private final float cutout;

    private RenderType(Builder b) {
        name = b.name;
        texture = b.texture;
        mode = b.mode;
        translucent = b.translucent;
        additive = b.additive;
        cull = b.cull;
        light = b.light;
        diffuse = b.diffuse;
        depthWrite = b.depthWrite;
        depthTest = b.depthTest;
        cutout = b.cutout;
    }

    // Os quatro de bloco usam o atlas e esperam que as cores já venham com o sombreamento aplicado.

    public static RenderType solid() {
        return SOLID;
    }

    public static RenderType cutoutMipped() {
        return CUTOUT_MIPPED;
    }

    public static RenderType cutout() {
        return CUTOUT;
    }

    public static RenderType translucent() {
        return TRANSLUCENT;
    }

    /** As quatro camadas de bloco, na ordem em que são desenhadas. */
    public static List<RenderType> chunkBufferLayers() {
        return CHUNK_LAYERS;
    }

    public static RenderType lines() {
        return LINES;
    }

    // Os de entidade são sombreados pelas normais.

    public static RenderType entitySolid(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "entity_solid:" + texture,
            n -> builder(n).texture(texture)
                .diffuse()
                .build());
    }

    public static RenderType entityCutout(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "entity_cutout:" + texture,
            n -> builder(n).texture(texture)
                .diffuse()
                .cutout(0.1F)
                .build());
    }

    public static RenderType entityCutoutNoCull(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "entity_cutout_no_cull:" + texture,
            n -> builder(n).texture(texture)
                .diffuse()
                .cutout(0.1F)
                .noCull()
                .build());
    }

    public static RenderType entityTranslucent(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "entity_translucent:" + texture,
            n -> builder(n).texture(texture)
                .diffuse()
                .cutout(0.1F)
                .translucent()
                .noCull()
                .build());
    }

    public static RenderType entityTranslucentCull(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "entity_translucent_cull:" + texture,
            n -> builder(n).texture(texture)
                .diffuse()
                .cutout(0.1F)
                .translucent()
                .build());
    }

    /** Letras: sem sombreamento e com a luz do lugar. */
    public static RenderType text(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "text:" + texture,
            n -> builder(n).texture(texture)
                .cutout(0.1F)
                .translucent()
                .build());
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    public boolean isTranslucent() {
        return translucent;
    }

    boolean usesLight() {
        return light;
    }

    int mode() {
        return mode;
    }

    void setup() {
        if (texture == null) GL11.glDisable(GL11.GL_TEXTURE_2D);
        else Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
        if (diffuse) RenderHelper.enableStandardItemLighting();
        else RenderHelper.disableStandardItemLighting();
        GL11.glShadeModel(GL11.GL_SMOOTH);
        if (cull) GL11.glEnable(GL11.GL_CULL_FACE);
        else GL11.glDisable(GL11.GL_CULL_FACE);
        if (translucent) {
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper
                .glBlendFunc(GL11.GL_SRC_ALPHA, additive ? GL11.GL_ONE : GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        } else GL11.glDisable(GL11.GL_BLEND);
        if (cutout > 0) {
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, cutout);
        } else GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDepthMask(depthWrite);
        if (!depthTest) GL11.glDisable(GL11.GL_DEPTH_TEST);
        if (!light) OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
    }

    void clear() {
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glColor4f(1, 1, 1, 1);
        RenderHelper.enableStandardItemLighting();
    }

    @Override
    public String toString() {
        return "RenderType[" + name + "]";
    }

    public static final class Builder {

        private final String name;
        private ResourceLocation texture = TextureMap.locationBlocksTexture;
        private int mode = GL11.GL_QUADS;
        private boolean translucent;
        private boolean additive;
        private boolean cull = true;
        private boolean light = true;
        private boolean diffuse;
        private boolean depthWrite = true;
        private boolean depthTest = true;
        private float cutout;

        private Builder(String name) {
            this.name = name;
        }

        public Builder texture(ResourceLocation v) {
            texture = v;
            return this;
        }

        public Builder noTexture() {
            texture = null;
            return this;
        }

        public Builder mode(int v) {
            mode = v;
            return this;
        }

        public Builder translucent() {
            translucent = true;
            return this;
        }

        public Builder additive() {
            translucent = true;
            additive = true;
            return this;
        }

        public Builder noCull() {
            cull = false;
            return this;
        }

        public Builder fullBright() {
            light = false;
            return this;
        }

        /** Sombreia pelas normais, com as duas luzes do mundo. */
        public Builder diffuse() {
            diffuse = true;
            return this;
        }

        public Builder noDepthWrite() {
            depthWrite = false;
            return this;
        }

        public Builder noDepthTest() {
            depthTest = false;
            return this;
        }

        public Builder cutout(float threshold) {
            cutout = threshold;
            return this;
        }

        public RenderType build() {
            return new RenderType(this);
        }
    }
}
