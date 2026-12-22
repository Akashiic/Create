package com.simibubi.create.content.kinetics.base;

import com.akashic.modern.client.renderer.blockentity.BlockEntityRendererProvider;
import com.akashic.modern.world.level.block.state.BlockState;

public class ShaftRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T> {

	public ShaftRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected BlockState getRenderedBlockState(KineticBlockEntity be) {
		return shaft(getRotationAxisOf(be));
	}

}
