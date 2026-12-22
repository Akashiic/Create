package com.simibubi.create.foundation.item.render;

import com.akashic.modern.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import com.akashic.modern.client.renderer.BlockEntityWithoutLevelRenderer;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.world.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;

public abstract class CustomRenderedItemModelRenderer extends BlockEntityWithoutLevelRenderer {

	public CustomRenderedItemModelRenderer() {
		super(null, null);
	}

	@Override
	public void renderByItem(ItemStack stack, ItemDisplayContext transformType, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
		CustomRenderedItemModel mainModel = (CustomRenderedItemModel) Minecraft.getMinecraft()
			.getItemRenderer()
			.getModel(stack, null, null, 0);
		PartialItemModelRenderer renderer = PartialItemModelRenderer.of(stack, transformType, ms, buffer, overlay);

		ms.pushPose();
		ms.translate(0.5F, 0.5F, 0.5F);
		render(stack, mainModel, renderer, transformType, ms, buffer, light, overlay);
		ms.popPose();
	}

	protected abstract void render(ItemStack stack, CustomRenderedItemModel model, PartialItemModelRenderer renderer, ItemDisplayContext transformType,
		PoseStack ms, MultiBufferSource buffer, int light, int overlay);

}
