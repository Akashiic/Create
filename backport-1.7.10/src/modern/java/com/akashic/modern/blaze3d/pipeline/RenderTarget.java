package com.akashic.modern.blaze3d.pipeline;

import java.nio.ByteBuffer;

import net.minecraft.client.renderer.OpenGlHelper;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

/** Imagem fora da tela em que se desenha, com profundidade e, a pedido, estêncil. */
public class RenderTarget {

    public int width;
    public int height;
    public int viewWidth;
    public int viewHeight;
    public final boolean useDepth;
    public int frameBufferId = -1;
    protected int colorTextureId = -1;
    protected int depthBufferId = -1;
    public int filterMode;
    private final float[] clearColor = { 1, 1, 1, 0 };
    private boolean stencil;

    public RenderTarget(boolean useDepth) {
        this.useDepth = useDepth;
    }

    public void resize(int width, int height, boolean clearError) {
        if (frameBufferId >= 0) destroyBuffers();
        createBuffers(width, height, clearError);
        OpenGlHelper.func_153171_g(GL30.GL_FRAMEBUFFER, 0);
    }

    public void createBuffers(int width, int height, boolean clearError) {
        this.width = viewWidth = width;
        this.height = viewHeight = height;
        frameBufferId = GL30.glGenFramebuffers();
        colorTextureId = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, colorTextureId);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexImage2D(
            GL11.GL_TEXTURE_2D,
            0,
            GL11.GL_RGBA8,
            width,
            height,
            0,
            GL11.GL_RGBA,
            GL11.GL_UNSIGNED_BYTE,
            (ByteBuffer) null);
        setFilterMode(GL11.GL_NEAREST);
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, frameBufferId);
        GL30.glFramebufferTexture2D(
            GL30.GL_FRAMEBUFFER,
            GL30.GL_COLOR_ATTACHMENT0,
            GL11.GL_TEXTURE_2D,
            colorTextureId,
            0);
        if (useDepth) {
            depthBufferId = GL30.glGenRenderbuffers();
            GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, depthBufferId);
            GL30.glRenderbufferStorage(
                GL30.GL_RENDERBUFFER,
                stencil ? GL30.GL_DEPTH24_STENCIL8 : GL14.GL_DEPTH_COMPONENT24,
                width,
                height);
            GL30.glFramebufferRenderbuffer(
                GL30.GL_FRAMEBUFFER,
                stencil ? GL30.GL_DEPTH_STENCIL_ATTACHMENT : GL30.GL_DEPTH_ATTACHMENT,
                GL30.GL_RENDERBUFFER,
                depthBufferId);
            GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, 0);
        }
        int status = GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER);
        if (status != GL30.GL_FRAMEBUFFER_COMPLETE)
            throw new IllegalStateException("Framebuffer incompleto: 0x" + Integer.toHexString(status));
        clear(clearError);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
    }

    public void destroyBuffers() {
        unbindWrite();
        if (depthBufferId >= 0) GL30.glDeleteRenderbuffers(depthBufferId);
        if (colorTextureId >= 0) GL11.glDeleteTextures(colorTextureId);
        if (frameBufferId >= 0) GL30.glDeleteFramebuffers(frameBufferId);
        depthBufferId = colorTextureId = frameBufferId = -1;
    }

    public void enableStencil() {
        if (stencil) return;
        stencil = true;
        resize(viewWidth, viewHeight, false);
    }

    public boolean isStencilEnabled() {
        return stencil;
    }

    public void setFilterMode(int mode) {
        filterMode = mode;
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, colorTextureId);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, mode);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, mode);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
    }

    public void setClearColor(float r, float g, float b, float a) {
        clearColor[0] = r;
        clearColor[1] = g;
        clearColor[2] = b;
        clearColor[3] = a;
    }

    public void clear(boolean clearError) {
        bindWrite(true);
        GL11.glClearColor(clearColor[0], clearColor[1], clearColor[2], clearColor[3]);
        int mask = GL11.GL_COLOR_BUFFER_BIT;
        if (useDepth) {
            GL11.glClearDepth(1);
            mask |= GL11.GL_DEPTH_BUFFER_BIT;
        }
        GL11.glClear(mask);
        unbindWrite();
    }

    public void bindWrite(boolean setViewport) {
        OpenGlHelper.func_153171_g(GL30.GL_FRAMEBUFFER, frameBufferId);
        if (setViewport) GL11.glViewport(0, 0, viewWidth, viewHeight);
    }

    public void unbindWrite() {
        OpenGlHelper.func_153171_g(GL30.GL_FRAMEBUFFER, 0);
    }

    public void bindRead() {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, colorTextureId);
    }

    public void unbindRead() {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
    }

    public int getColorTextureId() {
        return colorTextureId;
    }
}
