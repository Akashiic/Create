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
    private static final RenderType ENTITY_GLINT = builder("entity_glint").glint(1)
        .build();
    private static final RenderType GLINT = builder("glint").glint(8)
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
    private final boolean additive;
    private final boolean cull;
    private final boolean light;
    private final boolean diffuse;
    private final boolean depthWrite;
    private final boolean depthTest;
    private final float cutout;
    private final int depthFunc;
    private final boolean polygonOffset;
    private final boolean multiply;
    private final boolean colorWrite;
    private final boolean invert;
    private final float glint;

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
        depthFunc = b.depthFunc;
        polygonOffset = b.polygonOffset;
        multiply = b.multiply;
        colorWrite = b.colorWrite;
        invert = b.invert;
        glint = b.glint;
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

    /** Armadura. A do jogo moderno só difere por desenhar um pouco à frente do corpo, que aqui é menor que ela. */
    public static RenderType armorCutoutNoCull(ResourceLocation texture) {
        return entityCutoutNoCull(texture);
    }

    /** O brilho de encantado, por cima do que já foi desenhado com a mesma forma. */
    public static RenderType entityGlint() {
        return ENTITY_GLINT;
    }

    public static RenderType armorEntityGlint() {
        return ENTITY_GLINT;
    }

    /** O mesmo, para modelos com a textura no atlas, em que cada desenho ocupa um pedaço pequeno. */
    public static RenderType glint() {
        return GLINT;
    }

    /** Rachaduras de um bloco que está quebrando. */
    public static RenderType crumbling(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "crumbling:" + texture,
            n -> builder(n).texture(texture)
                .multiply()
                .cutout(0.1F)
                .fullBright()
                .noDepthWrite()
                .polygonOffset()
                .build());
    }

    /** Transparência dos dois lados e luz sem relevo. */
    public static RenderType entitySmoothCutout(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "entity_smooth_cutout:" + texture,
            n -> builder(n).texture(texture)
                .diffuse()
                .cutout(0.5F)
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

    /** Transparente e sem escrever a profundidade, para o que fica colado em outra superfície, como as sombras. */
    public static RenderType entityNoOutline(ResourceLocation texture) {
        return BY_TEXTURE.computeIfAbsent(
            "entity_no_outline:" + texture,
            n -> builder(n).texture(texture)
                .diffuse()
                .cutout(0.1F)
                .translucent()
                .noCull()
                .noDepthWrite()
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

    boolean isGlint() {
        return glint != 0;
    }

    void glint(Runnable draw) {
        drawGlint(glint, draw);
    }

    /**
     * Desenha duas vezes, com a textura do brilho correndo em sentidos diferentes. A textura e o resto do estado já
     * devem estar postos.
     *
     * @param scale 1 para o movimento das armaduras; outro valor para o dos itens, que é quantas vezes a textura do
     *              brilho se repete na do modelo
     */
    public static void drawGlint(float scale, Runnable draw) {
        float time = Minecraft.getSystemTime() % 1_000_000 / 50F;
        GL11.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE);
        GL11.glColor4f(0.38F, 0.19F, 0.608F, 1);
        for (int pass = 0; pass < 2; pass++) {
            GL11.glMatrixMode(GL11.GL_TEXTURE);
            GL11.glPushMatrix();
            GL11.glLoadIdentity();
            if (scale == 1) {
                GL11.glScalef(1 / 3F, 1 / 3F, 1 / 3F);
                GL11.glRotatef(30 - pass * 60, 0, 0, 1);
                GL11.glTranslatef(0, time * (0.001F + pass * 0.003F) * 20, 0);
            } else {
                GL11.glTranslatef(pass == 0 ? time / 60 : -time / 97.46F, 0, 0);
                GL11.glRotatef(pass == 0 ? -50 : 10, 0, 0, 1);
                GL11.glScalef(scale, scale, scale);
            }
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            draw.run();
            GL11.glMatrixMode(GL11.GL_TEXTURE);
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
        }
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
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
        if (multiply) {
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper.glBlendFunc(GL11.GL_DST_COLOR, GL11.GL_SRC_COLOR, 1, 0);
        } else if (translucent) {
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper
                .glBlendFunc(GL11.GL_SRC_ALPHA, additive ? GL11.GL_ONE : GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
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
        private boolean additive;
        private boolean cull = true;
        private boolean light = true;
        private boolean diffuse;
        private boolean depthWrite = true;
        private boolean depthTest = true;
        private float cutout;
        private int depthFunc = GL11.GL_LEQUAL;
        private boolean polygonOffset;
        private boolean multiply;
        private boolean invert;
        private boolean colorWrite = true;
        private float glint;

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

        /**
         * Cor e movimento do brilho de encantado; só pinta onde a mesma forma já está.
         *
         * @param scale quantas vezes a textura do brilho se repete na do modelo; 1 é o de armadura
         */
        Builder glint(float scale) {
            glint = scale;
            return texture(new ResourceLocation("textures/misc/enchanted_item_glint.png")).translucent().noCull()
                .fullBright()
                .noDepthWrite()
                .depthFunc(GL11.GL_EQUAL);
        }

        /** Escurece e clareia o que já está desenhado, como as rachaduras. */
        Builder multiply() {
            multiply = true;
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
