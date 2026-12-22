package com.akashic.modern.blaze3d.systems;

import java.nio.FloatBuffer;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;

import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

import com.akashic.modern.blaze3d.platform.GlStateManager;
import com.akashic.modern.blaze3d.shaders.FogShape;
import com.akashic.modern.blaze3d.vertex.Tesselator;
import com.akashic.modern.blaze3d.vertex.VertexSorting;

/** Estado do OpenGL com os nomes do jogo moderno. Os "shaders" são ignorados: no 1.7.10 o formato dos vértices basta. */
public final class RenderSystem {

    private static final float[] SHADER_COLOR = { 1, 1, 1, 1 };
    /** As duas luzes do mundo, no espaço dele. */
    private static final Vector3f[] LEVEL_LIGHTS = { new Vector3f(0.2F, 1, -0.7F).normalize(),
        new Vector3f(-0.2F, 1, 0.7F).normalize() };
    private static final Vector3f[] LIGHTS = { new Vector3f(LEVEL_LIGHTS[0]), new Vector3f(LEVEL_LIGHTS[1]) };

    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);
    private static final ModelViewStack MODEL_VIEW = new ModelViewStack();
    private static final Matrix4f SAVED_PROJECTION = new Matrix4f();
    private static ResourceLocation texture;
    private static int textureId = -1;

    private RenderSystem() {}

    public static boolean isOnRenderThread() {
        return Minecraft.getMinecraft()
            .func_152345_ab();
    }

    public static void assertOnRenderThread() {
        if (!isOnRenderThread()) throw new IllegalStateException("Fora da thread de desenho");
    }

    public static void recordRenderCall(Runnable call) {
        if (isOnRenderThread()) call.run();
        else Minecraft.getMinecraft()
            .func_152344_a(call);
    }

    public static Tesselator renderThreadTesselator() {
        return Tesselator.getInstance();
    }

    // Textura e cor

    public static void setShader(Supplier<?> shader) {}

    /** A névoa do 1.7.10 só tem um formato. */
    public static void setShaderFogShape(FogShape shape) {}

    public static void setShaderTexture(int unit, ResourceLocation location) {
        if (unit != 0) return;
        texture = location;
        textureId = -1;
    }

    public static void setShaderTexture(int unit, int id) {
        if (unit != 0) return;
        texture = null;
        textureId = id;
    }

    /** Liga a textura pedida por último. Para uso de quem desenha. */
    public static void bindShaderTexture(boolean wanted) {
        if (!wanted) return;
        if (texture != null) Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
        else if (textureId >= 0) GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
    }

    public static void setShaderColor(float r, float g, float b, float a) {
        SHADER_COLOR[0] = r;
        SHADER_COLOR[1] = g;
        SHADER_COLOR[2] = b;
        SHADER_COLOR[3] = a;
        GL11.glColor4f(r, g, b, a);
    }

    public static float[] getShaderColor() {
        return SHADER_COLOR;
    }

    // Luz

    public static void setShaderLights(Vector3f first, Vector3f second) {
        LIGHTS[0].set(first);
        LIGHTS[1].set(second);
    }

    /** O nome antigo de {@link #setShaderLights}, que o Ponder ainda usa. */
    public static void setupLevelDiffuseLighting(Vector3f first, Vector3f second) {
        setShaderLights(first, second);
    }

    public static void setupLevelLights() {
        setShaderLights(LEVEL_LIGHTS[0], LEVEL_LIGHTS[1]);
    }

    /** Direções das luzes com que as máquinas sombreiam os próprios vértices. */
    public static Vector3f[] getShaderLights() {
        return LIGHTS;
    }

    // Interruptores

    public static void enableBlend() {
        GL11.glEnable(GL11.GL_BLEND);
    }

    public static void disableBlend() {
        GL11.glDisable(GL11.GL_BLEND);
    }

    public static void defaultBlendFunc() {
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
    }

    public static void blendFunc(int source, int dest) {
        GL11.glBlendFunc(source, dest);
    }

    public static void blendFunc(GlStateManager.SourceFactor source, GlStateManager.DestFactor dest) {
        GL11.glBlendFunc(source.value, dest.value);
    }

    public static void blendFuncSeparate(GlStateManager.SourceFactor source, GlStateManager.DestFactor dest,
        GlStateManager.SourceFactor sourceAlpha, GlStateManager.DestFactor destAlpha) {
        OpenGlHelper.glBlendFunc(source.value, dest.value, sourceAlpha.value, destAlpha.value);
    }

    public static void blendEquation(int mode) {
        GL14.glBlendEquation(mode);
    }

    public static void enableDepthTest() {
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    public static void disableDepthTest() {
        GL11.glDisable(GL11.GL_DEPTH_TEST);
    }

    public static void depthFunc(int function) {
        GL11.glDepthFunc(function);
    }

    public static void depthMask(boolean write) {
        GL11.glDepthMask(write);
    }

    public static void colorMask(boolean r, boolean g, boolean b, boolean a) {
        GL11.glColorMask(r, g, b, a);
    }

    public static void enableCull() {
        GL11.glEnable(GL11.GL_CULL_FACE);
    }

    public static void disableCull() {
        GL11.glDisable(GL11.GL_CULL_FACE);
    }

    public static void enableScissor(int x, int y, int width, int height) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x, y, width, height);
    }

    public static void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    public static void enablePolygonOffset() {
        GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
    }

    public static void disablePolygonOffset() {
        GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
    }

    public static void polygonOffset(float factor, float units) {
        GL11.glPolygonOffset(factor, units);
    }

    public static void enableColorLogicOp() {
        GL11.glEnable(GL11.GL_COLOR_LOGIC_OP);
    }

    public static void disableColorLogicOp() {
        GL11.glDisable(GL11.GL_COLOR_LOGIC_OP);
    }

    public static void logicOp(GlStateManager.LogicOp op) {
        GL11.glLogicOp(op.value);
    }

    public static void stencilFunc(int function, int reference, int mask) {
        GL11.glStencilFunc(function, reference, mask);
    }

    public static void stencilMask(int mask) {
        GL11.glStencilMask(mask);
    }

    public static void stencilOp(int fail, int depthFail, int pass) {
        GL11.glStencilOp(fail, depthFail, pass);
    }

    public static void clear(int mask, boolean checkError) {
        GL11.glClear(mask);
    }

    public static void clearColor(float r, float g, float b, float a) {
        GL11.glClearColor(r, g, b, a);
    }

    /** No jogo moderno a neblina é sempre uma reta entre duas distâncias. */
    public static void setShaderFogStart(float distance) {
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
        GL11.glFogf(GL11.GL_FOG_START, distance);
    }

    public static void setShaderFogEnd(float distance) {
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
        GL11.glFogf(GL11.GL_FOG_END, distance);
    }

    public static void lineWidth(float width) {
        GL11.glLineWidth(width);
    }

    // Matrizes

    /** A projeção em uso. Mudar a matriz devolvida não muda a do OpenGL. */
    public static Matrix4f getProjectionMatrix() {
        return read(GL11.GL_PROJECTION_MATRIX, new Matrix4f());
    }

    public static void setProjectionMatrix(Matrix4f matrix, VertexSorting sorting) {
        load(GL11.GL_PROJECTION, matrix);
    }

    public static void backupProjectionMatrix() {
        SAVED_PROJECTION.set(getProjectionMatrix());
    }

    public static void restoreProjectionMatrix() {
        load(GL11.GL_PROJECTION, SAVED_PROJECTION);
    }

    /** Pilha da matriz de posição do OpenGL. Só vale depois de {@link #applyModelViewMatrix}. */
    public static Matrix4fStack getModelViewStack() {
        if (MODEL_VIEW.depth == 0) read(GL11.GL_MODELVIEW_MATRIX, MODEL_VIEW);
        return MODEL_VIEW;
    }

    public static void applyModelViewMatrix() {
        load(GL11.GL_MODELVIEW, MODEL_VIEW);
    }

    private static <M extends Matrix4f> M read(int name, M into) {
        MATRIX.clear();
        GL11.glGetFloat(name, MATRIX);
        into.set(MATRIX);
        return into;
    }

    private static void load(int mode, Matrix4f matrix) {
        MATRIX.clear();
        matrix.get(MATRIX);
        GL11.glMatrixMode(mode);
        GL11.glLoadMatrix(MATRIX);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
    }

    /** Sabe se alguém está no meio de uma mudança, para não perder o que foi empilhado. */
    private static final class ModelViewStack extends Matrix4fStack {

        private int depth;

        ModelViewStack() {
            super(16);
        }

        @Override
        public Matrix4fStack pushMatrix() {
            depth++;
            return super.pushMatrix();
        }

        @Override
        public Matrix4fStack popMatrix() {
            depth--;
            return super.popMatrix();
        }
    }
}
