package net.createmod.catnip.client.render.model;

import com.akashic.modern.blaze3d.vertex.MeshData;

import com.akashic.modern.client.renderer.RenderType;

public interface ShadeSeparatedResultConsumer {
	void accept(RenderType renderType, boolean shaded, MeshData data);
}
