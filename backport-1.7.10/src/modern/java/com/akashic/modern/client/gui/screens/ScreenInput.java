package com.akashic.modern.client.gui.screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.client.gui.components.events.ContainerEventHandler;

/** Lê o evento atual do LWJGL como o jogo moderno o entregaria: posição com fração e códigos GLFW. */
public final class ScreenInput {

    /** Quanto a roda do mouse anda por clique. */
    private static final double WHEEL_STEP = 120;

    public double mouseX;
    public double mouseY;
    public double dragX;
    public double dragY;

    /** @return quanto a roda girou */
    public double readMouse(GuiScreen screen) {
        Minecraft mc = Minecraft.getMinecraft();
        double x = (double) Mouse.getEventX() * screen.width / mc.displayWidth;
        double y = (double) (mc.displayHeight - 1 - Mouse.getEventY()) * screen.height / mc.displayHeight;
        dragX = x - mouseX;
        dragY = y - mouseY;
        mouseX = x;
        mouseY = y;
        return Mouse.getEventDWheel() / WHEEL_STEP;
    }

    public static int keyCode(int legacyKey) {
        return InputConstants.fromLegacy(legacyKey);
    }

    public static int modifiers() {
        return (ModernScreen.hasShiftDown() ? 1 : 0) | (ModernScreen.hasControlDown() ? 2 : 0)
            | (ModernScreen.hasAltDown() ? 4 : 0);
    }

    public static boolean isPrintable(char c) {
        return c >= ' ' && c != 127 && c != '§';
    }

    /** O 1.7.10 ignora teclas soltas; o jogo moderno as entrega. */
    public static void handleReleased(ContainerEventHandler screen) {
        if (Keyboard.getEventKeyState()) return;
        int key = Keyboard.getEventKey();
        if (key != 0) screen.keyReleased(keyCode(key), key, modifiers());
        // Letras montadas fora do teclado chegam sem tecla e, em alguns sistemas, como soltas.
        else if (isPrintable(Keyboard.getEventCharacter())) screen.charTyped(Keyboard.getEventCharacter(), modifiers());
    }
}
