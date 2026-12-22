package com.akashic.modern.client.renderer;

import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.BufferUtils;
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
    private static final RenderType GUI = gui("gui").build();
    private static final RenderType GUI_OVERLAY = gui("gui_overlay").noDepthTest()
        .noDepthWrite()
        .build();
    private static final RenderType GUI_HIGHLIGHT = gui("gui_text_highlight").noDepthTest()
        .invert()
        .build();
    private static final List<RenderType> CHUNK_LAYERS = List.of(SOLID, CUTOUT_MIPPED, CUTOUT, TRANSLUCENT);
    private static final Map<String, RenderType> BY_TEXTURE = new HashMap<>();

    private static FloatBuffer[] keptLights;

    private final String name;
    private final Runnable texture;
    private final int mode;
    private final boolean translucent;
    private final int blendSource;
    private final int blendTarget;
    private final boolean cull;
    private final boolean light;
    private final boolean diffuse;
    private final boolean depthWrite;
    private final boolean depthTest;
    private final float cutout;
    private final int depthFunc;
    private final boolean polygonOffset;
    private final boolean colorWrite;
    private final boolean invert;

    private RenderType(Builder b) {
        name = b.name;
        texture = b.texture;
        mode = b.mode;
        translucent = b.translucent;
        blendSource = b.blendSource;
        blendTarget = b.blendTarget;
        cull = b.cull;
        light = b.light;
        diffuse = b.diffuse;
        depthWrite = b.depthWrite;
        depthTest = b.depthTest;
        cutout = b.cutout;
        depthFunc = b.depthFunc;
        polygonOffset = b.polygonOffset;
        colorWrite = b.colorWrite;
        invert = b.invert;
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

    // Os das telas só têm cor.

    private static Builder gui(String name) {
        return builder(name).noTexture()
            .translucent()
            .fullBright();
    }

    public static RenderType gui() {
        return GUI;
    }

    public static RenderType guiOverlay() {
        return GUI_OVERLAY;
    }

    /** Inverte as cores do que está embaixo, como a seleção das caixas de texto. */
    public static RenderType guiTextHighlight() {
        return GUI_HIGHLIGHT;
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

    public static RenderType entitySmoothCutout(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "entity_smooth_cutout:" + texture,
            n -> builder(n).texture(texture)
                .diffuse()
                .cutout(0.5F)
                .noCull()
                .build());
    }

    /** As rachaduras de um bloco sendo quebrado, que escurecem ou clareiam o que está embaixo. */
    public static RenderType crumbling(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "crumbling:" + texture,
            n -> builder(n).texture(texture)
                .blend(GL11.GL_DST_COLOR, GL11.GL_SRC_COLOR)
                .cutout(0.1F)
                .noDepthWrite()
                .polygonOffset()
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

    /** Letras que aparecem através das paredes. */
    public static RenderType textSeeThrough(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "text_see_through:" + texture,
            n -> builder(n).texture(texture)
                .cutout(0.1F)
                .translucent()
                .noDepthTest()
                .noDepthWrite()
                .build());
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    /** Tamanho inicial da memória de quem junta vértices deste tipo. Ela cresce quando precisa. */
    public int bufferSize() {
        return 1536;
    }

    public boolean isTranslucent() {
        return translucent;
    }

    boolean usesDiffuse() {
        return diffuse;
    }

    boolean usesLight() {
        return light;
    }

    int mode() {
        return mode;
    }

    void setup() {
        if (texture == null) GL11.glDisable(GL11.GL_TEXTURE_2D);
        else {
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            texture.run();
        }
        if (diffuse) enableLights();
        else RenderHelper.disableStandardItemLighting();
        GL11.glShadeModel(GL11.GL_SMOOTH);
        if (cull) GL11.glEnable(GL11.GL_CULL_FACE);
        else GL11.glDisable(GL11.GL_CULL_FACE);
        if (translucent) {
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper
                .glBlendFunc(blendSource, blendTarget, 1, 0);
        } else GL11.glDisable(GL11.GL_BLEND);
        if (cutout > 0) {
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, cutout);
        } else GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDepthMask(depthWrite);
        if (depthTest) {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthFunc(depthFunc);
        } else GL11.glDisable(GL11.GL_DEPTH_TEST);
        if (polygonOffset) {
            GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
            GL11.glPolygonOffset(-1, -10);
        }
        if (invert) {
            GL11.glEnable(GL11.GL_COLOR_LOGIC_OP);
            GL11.glLogicOp(GL11.GL_OR_REVERSE);
        }
        if (!colorWrite) GL11.glColorMask(false, false, false, false);
        if (!light) OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
    }

    void clear() {
        clearExtras();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glColor4f(1, 1, 1, 1);
        enableLights();
    }

    /**
     * Roda {@code draw} com as luzes na direção em que já estão. Sem isto cada tipo as põe de novo com a matriz do momento,
     * e na mão ou em um inventário elas girariam junto com o item.
     */
    public static void keepingLights(Runnable draw) {
        FloatBuffer[] outer = keptLights;
        keptLights = new FloatBuffer[] { lightPosition(GL11.GL_LIGHT0), lightPosition(GL11.GL_LIGHT1) };
        try {
            draw.run();
        } finally {
            keptLights = outer;
        }
    }

    private static FloatBuffer lightPosition(int light) {
        FloatBuffer position = BufferUtils.createFloatBuffer(16);
        GL11.glGetLight(light, GL11.GL_POSITION, position);
        position.limit(4);
        return position;
    }

    private static void enableLights() {
        RenderHelper.enableStandardItemLighting();
        if (keptLights == null) return;
        // As posições lidas já estão no espaço da tela.
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glLight(GL11.GL_LIGHT0, GL11.GL_POSITION, keptLights[0]);
        GL11.glLight(GL11.GL_LIGHT1, GL11.GL_POSITION, keptLights[1]);
        GL11.glPopMatrix();
    }

    /** O estado em que o jogo moderno deixa as telas depois de desenhar com este tipo: sem mistura e sem profundidade. */
    void clearGui() {
        clearExtras();
        RenderHelper.disableStandardItemLighting();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDepthMask(true);
        if (depthTest) GL11.glDisable(GL11.GL_DEPTH_TEST);
        if (translucent) {
            GL11.glDisable(GL11.GL_BLEND);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        }
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glColor4f(1, 1, 1, 1);
    }

    private void clearExtras() {
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        if (polygonOffset) {
            GL11.glPolygonOffset(0, 0);
            GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
        }
        if (invert) GL11.glDisable(GL11.GL_COLOR_LOGIC_OP);
        if (!colorWrite) GL11.glColorMask(true, true, true, true);
    }

    @Override
    public String toString() {
        return "RenderType[" + name + "]";
    }

    public static final class Builder {

        private final String name;
        private Runnable texture = bind(TextureMap.locationBlocksTexture);
        private int mode = GL11.GL_QUADS;
        private boolean translucent;
        private int blendSource = GL11.GL_SRC_ALPHA;
        private int blendTarget = GL11.GL_ONE_MINUS_SRC_ALPHA;
        private boolean cull = true;
        private boolean light = true;
        private boolean diffuse;
        private boolean depthWrite = true;
        private boolean depthTest = true;
        private float cutout;
        private int depthFunc = GL11.GL_LEQUAL;
        private boolean polygonOffset;
        private boolean invert;
        private boolean colorWrite = true;

        private Builder(String name) {
            this.name = name;
        }

        public Builder texture(ResourceLocation v) {
            texture = bind(v);
            return this;
        }

        /** Para texturas que não são arquivos: {@code bind} liga a textura. */
        public Builder texture(Runnable bind) {
            texture = bind;
            return this;
        }

        private static Runnable bind(ResourceLocation location) {
            return () -> Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(location);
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
            return blend(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        }

        /** Mistura com o que já está na tela usando estes pesos do OpenGL. */
        public Builder blend(int source, int target) {
            translucent = true;
            blendSource = source;
            blendTarget = target;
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

        /** Comparação de profundidade do OpenGL, como {@code GL_GREATER}. */
        public Builder depthFunc(int v) {
            depthFunc = v;
            return this;
        }

        /** Só marca a profundidade. */
        public Builder noColorWrite() {
            colorWrite = false;
            return this;
        }

        /** Fica na frente do que estiver no mesmo plano. */
        public Builder polygonOffset() {
            polygonOffset = true;
            return this;
        }

        Builder invert() {
            invert = true;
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
