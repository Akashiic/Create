package com.akashic.modern.client;

import net.minecraft.client.Minecraft;

import org.lwjgl.input.Mouse;

/** Posição do mouse na janela, em pontos da tela a partir do canto de cima. */
public final class MouseHandler {

    public static final MouseHandler INSTANCE = new MouseHandler();

    private final Axis x = new Axis();
    private final Axis y = new Axis();

    private MouseHandler() {}

    public double xpos() {
        return x.get(realX());
    }

    public double ypos() {
        return y.get(realY());
    }

    /** Finge outra posição até o mouse se mover. */
    public void setXPos(double value) {
        x.set(value, realX());
    }

    public void setYPos(double value) {
        y.set(value, realY());
    }

    private static int realX() {
        return Mouse.getX();
    }

    private static int realY() {
        return Minecraft.getMinecraft().displayHeight - 1 - Mouse.getY();
    }

    public boolean isLeftPressed() {
        return Mouse.isButtonDown(0);
    }

    public boolean isRightPressed() {
        return Mouse.isButtonDown(1);
    }

    public boolean isMiddlePressed() {
        return Mouse.isButtonDown(2);
    }

    public boolean isMouseGrabbed() {
        return Mouse.isGrabbed();
    }

    private static final class Axis {

        private double value;
        private int setAt;
        private boolean faked;

        double get(int real) {
            if (faked && real == setAt) return value;
            faked = false;
            return real;
        }

        void set(double v, int real) {
            value = v;
            setAt = real;
            faked = v != real;
        }
    }
}
