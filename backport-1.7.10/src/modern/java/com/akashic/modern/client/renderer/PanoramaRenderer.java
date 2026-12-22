package com.akashic.modern.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.gui.GuiGraphics;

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
        spin = (spin + partialTick * DEGREES_PER_TICK) % 360;
        graphics.flush();
        cubeMap.render(minecraft, PITCH, -spin, fade);
    }
}
