package com.akashic.modern.client.renderer;

import java.io.IOException;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.blaze3d.platform.NativeImage;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.renderer.texture.DynamicTexture;

/** O panorama girando devagar. */
public class PanoramaRenderer {

    public static final ResourceLocation PANORAMA_OVERLAY = new ResourceLocation(
        "textures/gui/title/background/panorama_overlay.png");

    private static final float PITCH = 10;
    private static final float DEGREES_PER_TICK = 0.1F;

    private final Minecraft minecraft = Minecraft.getMinecraft();
    private final CubeMap cubeMap;
    private float spin;

    public PanoramaRenderer(CubeMap cubeMap) {
        this.cubeMap = cubeMap;
    }

    public void render(GuiGraphics graphics, int width, int height, float fade, float partialTick) {
        ensureOverlay();
        spin = (spin + partialTick * DEGREES_PER_TICK) % 360;
        graphics.flush();
        cubeMap.render(minecraft, PITCH, -spin, fade);
    }

    /**
     * O jogo moderno guarda em uma imagem o véu que o 1.7.10 desenha por cima do panorama com dois degradês, um branco que
     * some para baixo e um preto que some para cima. Aqui a imagem é pintada com a soma dos dois.
     */
    private void ensureOverlay() {
        if (minecraft.getTextureManager()
            .getTexture(PANORAMA_OVERLAY) != null) return;
        try {
            // Um pacote de recursos pode trazer a imagem de verdade.
            minecraft.getResourceManager()
                .getResource(PANORAMA_OVERLAY);
            return;
        } catch (IOException e) {
            // Não existe, que é o normal no 1.7.10.
        }
        NativeImage image = new NativeImage(16, 128, true);
        for (int y = 0; y < 128; y++) {
            float down = (y + 0.5F) / 128;
            float white = 0.5F * (1 - down);
            float black = 0.5F * down;
            float alpha = 1 - (1 - white) * (1 - black);
            int gray = Math.round(255 * white * (1 - black) / alpha);
            image.fillRect(0, y, 16, 1, Math.round(255 * alpha) << 24 | gray << 16 | gray << 8 | gray);
        }
        minecraft.getTextureManager()
            .loadTexture(PANORAMA_OVERLAY, new DynamicTexture(image));
    }
}
