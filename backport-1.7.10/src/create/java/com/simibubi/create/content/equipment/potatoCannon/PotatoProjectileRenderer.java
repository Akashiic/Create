package com.simibubi.create.content.equipment.potatoCannon;

import com.akashic.modern.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.entity.EntityRenderer;
import com.akashic.modern.client.renderer.entity.EntityRendererProvider;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import com.akashic.modern.world.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;

public class PotatoProjectileRenderer extends EntityRenderer<PotatoProjectileEntity> {

	public PotatoProjectileRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public void render(PotatoProjectileEntity entity, float yaw, float pt, PoseStack ms, MultiBufferSource buffer,
		int light) {
		ItemStack item = entity.getItem();
		if (item.isEmpty())
			return;
		ms.pushPose();
		ms.translate(0, entity.getBoundingBoxAABB()
			.getYsize() / 2 - 1 / 8f, 0);
		entity.getRenderMode()
			.transform(ms, entity, pt);

		Minecraft.getMinecraft()
			.getItemRenderer()
			.renderStatic(item, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, ms, buffer, entity.level(),
				0);
		ms.popPose();
	}

	@Override
	public ResourceLocation getTextureLocation(PotatoProjectileEntity entity) {
		return null;
	}

}
