package net.createmod.catnip.client.render.model;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;

import com.akashic.modern.client.renderer.RenderType;

public interface ShadeSeparatedBufferSource {
	VertexConsumer getBuffer(RenderType chunkRenderType, boolean shade);
}
