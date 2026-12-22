package com.simibubi.create.content.trains.bogey;

import com.akashic.modern.blaze3d.vertex.PoseStack;

import com.akashic.modern.client.renderer.MultiBufferSource;
import net.minecraft.nbt.NBTTagCompound;

public interface BogeyRenderer {
	void render(NBTTagCompound bogeyData, float wheelAngle, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, boolean inContraption);
}
