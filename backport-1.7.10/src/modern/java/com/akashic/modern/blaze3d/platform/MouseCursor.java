package com.akashic.modern.blaze3d.platform;

import org.lwjgl.BufferUtils;
import org.lwjgl.LWJGLException;
import org.lwjgl.input.Cursor;
import org.lwjgl.input.Mouse;

/** Esconde o cursor sem prender o mouse na janela, trocando-o por um transparente. */
final class MouseCursor {

    private static Cursor empty;
    private static boolean hidden;

    private MouseCursor() {}

    static void setHidden(boolean hide) {
        if (hide == hidden) return;
        try {
            if (hide && empty == null) empty = new Cursor(1, 1, 0, 0, 1, BufferUtils.createIntBuffer(1), null);
            Mouse.setNativeCursor(hide ? empty : null);
            hidden = hide;
        } catch (LWJGLException e) {
            throw new IllegalStateException("Não foi possível trocar o cursor", e);
        }
    }
}
