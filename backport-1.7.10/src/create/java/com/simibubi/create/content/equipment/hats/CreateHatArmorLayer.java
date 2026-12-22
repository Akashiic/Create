package com.simibubi.create.content.equipment.hats;

import java.util.ArrayList;
import java.util.List;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.trains.schedule.hat.TrainHatInfo;
import com.simibubi.create.content.trains.schedule.hat.TrainHatInfoReloadListener;
import com.simibubi.create.foundation.mixin.accessor.AgeableListModelAccessor;
import com.simibubi.create.foundation.mixin.accessor.EntityRenderDispatcherAccessor;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.render.CachedBuffers;
import com.akashic.modern.client.model.AgeableListModel;
import com.akashic.modern.client.model.EntityModel;
import com.akashic.modern.client.model.HierarchicalModel;
import com.akashic.modern.client.model.geom.ModelPart;
import com.akashic.modern.client.model.geom.ModelPart.Cube;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.Sheets;
import com.akashic.modern.client.renderer.entity.EntityRenderDispatcher;
import com.akashic.modern.client.renderer.entity.EntityRenderer;
import com.akashic.modern.client.renderer.entity.LivingEntityRenderer;
import com.akashic.modern.client.renderer.entity.RenderLayerParent;
import com.akashic.modern.client.renderer.entity.layers.RenderLayer;
import com.akashic.modern.util.Mth;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.state.BlockState;

public class CreateHatArmorLayer<T extends EntityLivingBase, M extends EntityModel<T>> extends RenderLayer<T, M> {

	public CreateHatArmorLayer(RenderLayerParent<T, M> renderer) {
		super(renderer);
	}

	public void render(PoseStack ms, MultiBufferSource buffer, int light, EntityLivingBase entity, float limbSwing, float limbSwingAmount,
					   float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
		PartialModel hat = EntityHats.getHatFor(entity);
		if (hat == null)
			return;

		M entityModel = getParentModel();
		ms.pushPose();

		var msr = TransformStack.of(ms);
		TrainHatInfo info = TrainHatInfoReloadListener.getHatInfoFor(entity);
		List<ModelPart> partsToHead = new ArrayList<>();

		if (entityModel instanceof AgeableListModel<?> model) {
			if (model.young) {
				if (model.scaleHead) {
					float f = 1.5F / model.babyHeadScale;
					ms.scale(f, f, f);
				}
				ms.translate(0.0D, model.babyYHeadOffset / 16.0F, model.babyZHeadOffset / 16.0F);
			}

			ModelPart head = getHeadPart(model);
			if (head != null) {
				partsToHead.addAll(TrainHatInfo.getAdjustedPart(info, head, ""));
			}
		} else if (entityModel instanceof HierarchicalModel<?> model) {
			partsToHead.addAll(TrainHatInfo.getAdjustedPart(info, model.root(), "head"));
		}

		if (!partsToHead.isEmpty()) {
			partsToHead.forEach(part -> part.translateAndRotate(ms));

			ModelPart lastChild = partsToHead.get(partsToHead.size() - 1);
			if (!lastChild.isEmpty()) {
				Cube cube = lastChild.cubes.get(Mth.clamp(info.cubeIndex(), 0, lastChild.cubes.size() - 1));
				ms.translate(info.offset().x() / 16.0F, (cube.minY - cube.maxY + info.offset().y()) / 16.0F, info.offset().z() / 16.0F);
				float max = Math.max(cube.maxX - cube.minX, cube.maxZ - cube.minZ) / 8.0F * info.scale();
				ms.scale(max, max, max);
			}

			ms.scale(1, -1, -1);
			ms.translate(0, -2.25F / 16.0F, 0);
			msr.rotateXDegrees(-8.5F);
			BlockState air = Blocks.AIR.defaultBlockState();
			CachedBuffers.partial(hat, air)
				.disableDiffuse()
				.light(light)
				.renderInto(ms, buffer.getBuffer(Sheets.cutoutBlockSheet()));
		}

		ms.popPose();
	}

	public static void registerOnAll(EntityRenderDispatcher renderManager) {
		for (EntityRenderer<? extends EntityPlayer> renderer : renderManager.getSkinMap()
			.values())
			registerOn(renderer);
		for (EntityRenderer<?> renderer : ((EntityRenderDispatcherAccessor) renderManager).create$getRenderers().values())
			registerOn(renderer);
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	public static void registerOn(EntityRenderer<?> entityRenderer) {
		if (!(entityRenderer instanceof LivingEntityRenderer<?, ?> livingRenderer))
			return;

		EntityModel<?> model = livingRenderer.getModel();

		if (!(model instanceof HierarchicalModel) && !(model instanceof AgeableListModel))
			return;

		CreateHatArmorLayer<?, ?> layer = new CreateHatArmorLayer<>(livingRenderer);
		livingRenderer.addLayer((CreateHatArmorLayer) layer);
	}

	private static ModelPart getHeadPart(AgeableListModel<?> model) {
		for (ModelPart part : ((AgeableListModelAccessor) model).create$callHeadParts())
			return part;
		for (ModelPart part : ((AgeableListModelAccessor) model).create$callBodyParts())
			return part;
		return null;
	}
}
