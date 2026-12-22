package com.simibubi.create.content.logistics.tableCloth;

import java.util.List;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.logistics.depot.DepotRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.Direction;
import com.akashic.modern.util.Mth;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.Vec3;

public class TableClothRenderer extends SmartBlockEntityRenderer<TableClothBlockEntity> {

	public TableClothRenderer(Context context) {
		super(context);
	}

	@Override
	protected void renderSafe(TableClothBlockEntity blockEntity, float partialTicks, PoseStack ms,
		MultiBufferSource buffer, int light, int overlay) {
		super.renderSafe(blockEntity, partialTicks, ms, buffer, light, overlay);
		List<ItemStack> stacks = blockEntity.getItemsForRender();
		float rotationInRadians = Mth.DEG_TO_RAD * (180 - blockEntity.facing.toYRot());

		if (blockEntity.isShop()) {
			CachedBuffers
				.partial(blockEntity.sideOccluded ? AllPartialModels.TABLE_CLOTH_PRICE_TOP
					: AllPartialModels.TABLE_CLOTH_PRICE_SIDE, blockEntity.getBlockState())
				.rotateCentered(rotationInRadians, Direction.UP)
				.light(light)
				.overlay(overlay)
				.renderInto(ms, buffer.getBuffer(RenderType.cutout()));
		}

		ms.pushPose();
		TransformStack.of(ms)
			.rotateCentered(rotationInRadians, Direction.UP);
		for (int i = 0; i < stacks.size(); i++) {
			ItemStack entry = stacks.get(i);
			ms.pushPose();
			ms.translate(0.5f, 3 / 16f, 0.5f);

			if (stacks.size() > 1) {
				ms.mulPose(Axis.YP.rotationDegrees(i * (360f / stacks.size()) + 45f));
				ms.translate(0, i % 2 == 0 ? -0.005 : 0, 5 / 16f);
				ms.mulPose(Axis.YP.rotationDegrees(-i * (360f / stacks.size()) - 45f));
			}

			BakedModel bakedModel = Minecraft.getMinecraft()
				.getItemRenderer()
				.getModel(entry, null, null, 0);
			boolean blockItem = bakedModel.isGui3d();
			if (!blockItem)
				TransformStack.of(ms)
					.rotate(-rotationInRadians + Mth.PI, Direction.UP);

			DepotRenderer.renderItem(ms, buffer, light, OverlayTexture.NO_OVERLAY, entry, 0,
				null, Vec3.atCenterOf(blockEntity.getBlockPos()), true);
			ms.popPose();
		}

		ms.popPose();
	}

}
