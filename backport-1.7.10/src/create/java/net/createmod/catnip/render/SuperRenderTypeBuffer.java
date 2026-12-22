package net.createmod.catnip.render;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;

import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;

public interface SuperRenderTypeBuffer extends MultiBufferSource {
	VertexConsumer getEarlyBuffer(RenderType type);

	VertexConsumer getBuffer(RenderType type);

	VertexConsumer getLateBuffer(RenderType type);

	void draw();

	void draw(RenderType type);
}
