package com.akashic.modern.blaze3d.platform;

import org.lwjgl.opengl.GL11;

public final class GlUtil {

    private GlUtil() {}

    public static String getVendor() {
        return GL11.glGetString(GL11.GL_VENDOR);
    }

    public static String getRenderer() {
        return GL11.glGetString(GL11.GL_RENDERER);
    }

    public static String getOpenGLVersion() {
        return GL11.glGetString(GL11.GL_VERSION);
    }
}
