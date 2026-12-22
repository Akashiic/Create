package com.simibubi.create.foundation.model;

import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import net.minecraft.world.IBlockAccess;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.neoforge.client.model.BakedModelWrapper;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.neoforge.client.model.data.ModelData.Builder;

public abstract class BakedModelWrapperWithData extends BakedModelWrapper<BakedModel> {

	public BakedModelWrapperWithData(BakedModel originalModel) {
		super(originalModel);
	}

	@Override
	public final ModelData getModelData(IBlockAccess world, BlockPos pos, BlockState state, ModelData blockEntityData) {
		Builder builder = ModelData.builder();
		if (originalModel instanceof BakedModelWrapperWithData)
			((BakedModelWrapperWithData) originalModel).gatherModelData(builder, world, pos, state, blockEntityData);
		gatherModelData(builder, world, pos, state, blockEntityData);
		return builder.build();
	}

	protected abstract ModelData.Builder gatherModelData(ModelData.Builder builder, IBlockAccess world,
		BlockPos pos, BlockState state, ModelData blockEntityData);

}
