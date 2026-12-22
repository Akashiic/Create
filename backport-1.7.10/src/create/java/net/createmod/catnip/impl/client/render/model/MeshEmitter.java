package net.createmod.catnip.impl.client.render.model;

import com.akashic.modern.blaze3d.vertex.BufferBuilder;
import com.akashic.modern.blaze3d.vertex.ByteBufferBuilder;
import com.akashic.modern.blaze3d.vertex.DefaultVertexFormat;
import com.akashic.modern.blaze3d.vertex.VertexFormat;

import net.createmod.catnip.client.render.model.ShadeSeparatedResultConsumer;
import com.akashic.modern.client.renderer.RenderType;

// Modified from https://github.com/Engine-Room/Flywheel/blob/2f67f54c8898d91a48126c3c753eefa6cd224f84/fabric/src/lib/java/dev/engine_room/flywheel/lib/model/baked/MeshEmitter.java
class MeshEmitter {
	private final RenderType renderType;
	private final ByteBufferBuilder byteBufferBuilder;
	private BufferBuilder bufferBuilder;

	private ShadeSeparatedResultConsumer resultConsumer;
	private boolean currentShade;

	MeshEmitter(RenderType renderType) {
		this.renderType = renderType;
		this.byteBufferBuilder = new ByteBufferBuilder(renderType.bufferSize());
	}

	public void prepare(ShadeSeparatedResultConsumer resultConsumer) {
		this.resultConsumer = resultConsumer;
	}

	public void end() {
		if (bufferBuilder != null) {
			emit();
		}
		resultConsumer = null;
	}

	public BufferBuilder getBuffer(boolean shade) {
		prepareForGeometry(shade);
		return bufferBuilder;
	}

	private void prepareForGeometry(boolean shade) {
		if (bufferBuilder == null) {
			bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
		} else if (shade != currentShade) {
			emit();
			bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
		}

		currentShade = shade;
	}

	private void emit() {
		var data = bufferBuilder.build();
		bufferBuilder = null;

		if (data != null) {
			resultConsumer.accept(renderType, currentShade, data);
			data.close();
		}
	}
}
