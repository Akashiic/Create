package com.akashic.modern.blaze3d.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

/** Tamanho da janela e da interface. */
public final class Window {

    public static final Window INSTANCE = new Window();

    private Window() {}

    private static ScaledResolution scaled() {
        Minecraft mc = Minecraft.getMinecraft();
        return new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
    }

    public int getGuiScaledWidth() {
        return scaled().getScaledWidth();
    }

    public int getGuiScaledHeight() {
        return scaled().getScaledHeight();
    }

    public double getGuiScale() {
        return scaled().getScaleFactor();
    }

    public int getWidth() {
        return Minecraft.getMinecraft().displayWidth;
    }

    public int getHeight() {
        return Minecraft.getMinecraft().displayHeight;
    }

    public int getScreenWidth() {
        return getWidth();
    }

    public int getScreenHeight() {
        return getHeight();
    }

    /** O identificador só serve para repassar a {@link InputConstants#isKeyDown}, que o ignora. */
    public long getWindow() {
        return 0;
    }
}
