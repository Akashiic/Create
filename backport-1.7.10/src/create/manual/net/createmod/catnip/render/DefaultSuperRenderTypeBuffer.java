package net.createmod.catnip.render;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;

/** Três grupos de vértices, desenhados um depois do outro. */
public class DefaultSuperRenderTypeBuffer implements SuperRenderTypeBuffer {

    private static final DefaultSuperRenderTypeBuffer INSTANCE = new DefaultSuperRenderTypeBuffer();

    protected final MultiBufferSource.BufferSource earlyBuffer = MultiBufferSource.immediate();
    protected final MultiBufferSource.BufferSource defaultBuffer = MultiBufferSource.immediate();
    protected final MultiBufferSource.BufferSource lateBuffer = MultiBufferSource.immediate();

    public static DefaultSuperRenderTypeBuffer getInstance() {
        return INSTANCE;
    }

    @Override
    public VertexConsumer getEarlyBuffer(RenderType type) {
        return earlyBuffer.getBuffer(type);
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        return defaultBuffer.getBuffer(type);
    }

    @Override
    public VertexConsumer getLateBuffer(RenderType type) {
        return lateBuffer.getBuffer(type);
    }

    @Override
    public void drawLater(Matrix4f pose, int light, Runnable draw) {
        defaultBuffer.drawLater(pose, light, draw);
    }

    @Override
    public void draw() {
        earlyBuffer.endBatch();
        defaultBuffer.endBatch();
        lateBuffer.endBatch();
    }

    @Override
    public void draw(RenderType type) {
        earlyBuffer.endBatch(type);
        defaultBuffer.endBatch(type);
        lateBuffer.endBatch(type);
    }
}
