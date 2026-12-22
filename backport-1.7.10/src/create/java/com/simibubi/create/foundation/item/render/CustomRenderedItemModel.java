package com.simibubi.create.foundation.item.render;

import com.akashic.modern.blaze3d.vertex.PoseStack;

import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.akashic.modern.neoforge.client.model.BakedModelWrapper;

public class CustomRenderedItemModel extends BakedModelWrapper<BakedModel> {

	public CustomRenderedItemModel(BakedModel originalModel) {
		super(originalModel);
	}

	@Override
	public boolean isCustomRenderer() {
		return true;
	}

	@Override
	public BakedModel applyTransform(ItemDisplayContext cameraItemDisplayContext, PoseStack mat,
		boolean leftHand) {
		// Super call returns originalModel, but we want to return this, else BEWLR
		// won't be used.
		super.applyTransform(cameraItemDisplayContext, mat, leftHand);
		return this;
	}

	public BakedModel getOriginalModel() {
		return originalModel;
	}

}
