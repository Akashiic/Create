package com.akashic.modern.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;

import com.akashic.modern.blaze3d.pipeline.RenderTarget;

/** A imagem em que o 1.7.10 desenha o jogo. Quem a cria e muda de tamanho é ele. */
public final class MainRenderTarget extends RenderTarget {

    private static final MainRenderTarget INSTANCE = new MainRenderTarget();

    private MainRenderTarget() {
        super(true);
    }

    public static MainRenderTarget get() {
        INSTANCE.refresh();
        return INSTANCE;
    }

    private void refresh() {
        Minecraft mc = Minecraft.getMinecraft();
        Framebuffer game = mc.getFramebuffer();
        // Sem suporte a framebuffers o jogo desenha direto na janela, que é o número 0.
        boolean direct = game == null || !OpenGlHelper.isFramebufferEnabled();
        frameBufferId = direct ? 0 : game.framebufferObject;
        colorTextureId = direct ? 0 : game.framebufferTexture;
        width = direct ? mc.displayWidth : game.framebufferTextureWidth;
        height = direct ? mc.displayHeight : game.framebufferTextureHeight;
        viewWidth = direct ? mc.displayWidth : game.framebufferWidth;
        viewHeight = direct ? mc.displayHeight : game.framebufferHeight;
    }

    @Override
    public void resize(int width, int height, boolean clearError) {
        throw new UnsupportedOperationException("O tamanho da tela é do jogo");
    }

    @Override
    public void destroyBuffers() {
        throw new UnsupportedOperationException("A imagem da tela é do jogo");
    }

    @Override
    public void enableStencil() {
        throw new UnsupportedOperationException("A imagem da tela é do jogo");
    }
}
