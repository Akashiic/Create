package com.akashic.modern.blaze3d.platform;

import net.minecraft.client.renderer.OpenGlHelper;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class GlStateManager {

    private GlStateManager() {}

    public static void _glBindFramebuffer(int target, int id) {
        OpenGlHelper.func_153171_g(target, id);
    }

    public static void _glBlitFrameBuffer(int x0, int y0, int x1, int y1, int tx0, int ty0, int tx1, int ty1, int mask,
        int filter) {
        GL30.glBlitFramebuffer(x0, y0, x1, y1, tx0, ty0, tx1, ty1, mask, filter);
    }

    public static void _enableScissorTest() {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
    }

    public static void _disableScissorTest() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    public enum SourceFactor {

        DST_ALPHA(GL11.GL_DST_ALPHA),
        DST_COLOR(GL11.GL_DST_COLOR),
        ONE(GL11.GL_ONE),
        ONE_MINUS_DST_ALPHA(GL11.GL_ONE_MINUS_DST_ALPHA),
        ONE_MINUS_DST_COLOR(GL11.GL_ONE_MINUS_DST_COLOR),
        ONE_MINUS_SRC_ALPHA(GL11.GL_ONE_MINUS_SRC_ALPHA),
        ONE_MINUS_SRC_COLOR(GL11.GL_ONE_MINUS_SRC_COLOR),
        SRC_ALPHA(GL11.GL_SRC_ALPHA),
        SRC_COLOR(GL11.GL_SRC_COLOR),
        ZERO(GL11.GL_ZERO);

        public final int value;

        SourceFactor(int value) {
            this.value = value;
        }
    }

    public enum DestFactor {

        DST_ALPHA(GL11.GL_DST_ALPHA),
        DST_COLOR(GL11.GL_DST_COLOR),
        ONE(GL11.GL_ONE),
        ONE_MINUS_DST_ALPHA(GL11.GL_ONE_MINUS_DST_ALPHA),
        ONE_MINUS_DST_COLOR(GL11.GL_ONE_MINUS_DST_COLOR),
        ONE_MINUS_SRC_ALPHA(GL11.GL_ONE_MINUS_SRC_ALPHA),
        ONE_MINUS_SRC_COLOR(GL11.GL_ONE_MINUS_SRC_COLOR),
        SRC_ALPHA(GL11.GL_SRC_ALPHA),
        SRC_COLOR(GL11.GL_SRC_COLOR),
        ZERO(GL11.GL_ZERO);

        public final int value;

        DestFactor(int value) {
            this.value = value;
        }
    }

    public enum LogicOp {

        AND(GL11.GL_AND),
        COPY(GL11.GL_COPY),
        INVERT(GL11.GL_INVERT),
        OR(GL11.GL_OR),
        OR_REVERSE(GL11.GL_OR_REVERSE),
        XOR(GL11.GL_XOR);

        public final int value;

        LogicOp(int value) {
            this.value = value;
        }
    }
}
