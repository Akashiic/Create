package com.akashic.modern.blaze3d.platform;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class GlConst {

    public static final int GL_FRAMEBUFFER = GL30.GL_FRAMEBUFFER;
    public static final int GL_READ_FRAMEBUFFER = GL30.GL_READ_FRAMEBUFFER;
    public static final int GL_DRAW_FRAMEBUFFER = GL30.GL_DRAW_FRAMEBUFFER;
    public static final int GL_COLOR_BUFFER_BIT = GL11.GL_COLOR_BUFFER_BIT;
    public static final int GL_DEPTH_BUFFER_BIT = GL11.GL_DEPTH_BUFFER_BIT;
    public static final int GL_STENCIL_BUFFER_BIT = GL11.GL_STENCIL_BUFFER_BIT;

    private GlConst() {}
}
