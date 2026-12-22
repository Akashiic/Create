package com.simibubi.create.content.equipment.goggles;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.akashic.modern.neoforge.client.model.BakedModelWrapper;

public class GogglesModel extends BakedModelWrapper<BakedModel> {

	public GogglesModel(BakedModel template) {
		super(template);
	}

	@Override
	public BakedModel applyTransform(ItemDisplayContext cameraItemDisplayContext, PoseStack mat, boolean leftHanded) {
		if (cameraItemDisplayContext == ItemDisplayContext.HEAD)
			return AllPartialModels.GOGGLES.get()
				.applyTransform(cameraItemDisplayContext, mat, leftHanded);
		return super.applyTransform(cameraItemDisplayContext, mat, leftHanded);
	}

}
