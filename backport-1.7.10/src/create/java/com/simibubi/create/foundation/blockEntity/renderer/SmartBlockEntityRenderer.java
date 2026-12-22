package com.simibubi.create.foundation.blockEntity.renderer;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.redstone.link.LinkRenderer;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.blockentity.BlockEntityRendererProvider;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.HitResult.Type;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.ext.FontExt;

public class SmartBlockEntityRenderer<T extends SmartBlockEntity> extends SafeBlockEntityRenderer<T> {

	public SmartBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	protected void renderSafe(T blockEntity, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light,
			int overlay) {
		FilteringRenderer.renderOnBlockEntity(blockEntity, partialTicks, ms, buffer, light, overlay);
		LinkRenderer.renderOnBlockEntity(blockEntity, partialTicks, ms, buffer, light, overlay);
	}

	protected void renderNameplateOnHover(T blockEntity, Component tag, float yOffset, PoseStack ms,
		MultiBufferSource buffer, int light) {
		Minecraft mc = Minecraft.getMinecraft();
		if (blockEntity.isVirtual())
			return;
		if (mc.thePlayer.distanceToSqr(Vec3.atCenterOf(blockEntity.getBlockPos())) > 4096.0f)
			return;
		HitResult hitResult = mc.getHitResult();
		if (!(hitResult instanceof BlockHitResult bhr) || bhr.getType() == Type.MISS || !bhr.getBlockPos()
			.equals(blockEntity.getBlockPos()))
			return;

		float f = yOffset + 0.25f;
		ms.pushPose();
		ms.translate(0.5, f, 0.5);
		ms.mulPose(mc.getEntityRenderDispatcher()
			.cameraOrientation());
		ms.scale(0.025F, -0.025F, 0.025F);
		Matrix4f matrix4f = ms.last()
			.pose();
		float f2 = Minecraft.getMinecraft().gameSettings.getBackgroundOpacity(0.25F);
		int j = (int) (f2 * 255.0F) << 24;
		FontRenderer font = mc.fontRenderer;
		float f1 = (float) (-font.width(tag) / 2);
		font.drawInBatch(tag, f1, (float) 0, 553648127, false, matrix4f, buffer, FontExt.DisplayMode.SEE_THROUGH, j,
			light);
		font.drawInBatch(tag, f1, (float) 0, -1, false, matrix4f, buffer, FontExt.DisplayMode.NORMAL, 0, light);
		ms.popPose();
	}

}
