package com.simibubi.create.content.decoration.copycat;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.model.BakedModelHelper;
import com.simibubi.create.foundation.model.BakedQuadHelper;

import net.createmod.catnip.data.Iterate;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import java.util.Random;
import com.akashic.modern.world.level.block.DirectionalBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforge.client.model.data.ModelData;

public class CopycatPanelModel extends CopycatModel {

	protected static final AABB CUBE_AABB = new AABB(BlockPos.ZERO);

	public CopycatPanelModel(BakedModel originalModel) {
		super(originalModel);
	}

	@Override
	protected List<BakedQuad> getCroppedQuads(BlockState state, Direction side, Random rand, BlockState material,
		ModelData wrappedData, RenderType renderType) {
		Direction facing = state.getOptionalValue(CopycatPanelBlock.FACING)
			.orElse(Direction.UP);
		BlockRenderDispatcher blockRenderer = Minecraft.getMinecraft()
			.getBlockRenderer();

		BlockState specialCopycatModelState = null;
		if (CopycatSpecialCases.isBarsMaterial(material))
			specialCopycatModelState = AllBlocks.COPYCAT_BARS.getDefaultState();
		if (CopycatSpecialCases.isTrapdoorMaterial(material))
			return blockRenderer.getBlockModel(material)
				.getQuads(material, side, rand, wrappedData, renderType);

		if (specialCopycatModelState != null) {
			BakedModel blockModel =
				blockRenderer.getBlockModel(specialCopycatModelState.setValue(DirectionalBlock.FACING, facing));
			if (blockModel instanceof CopycatModel cm)
				return cm.getCroppedQuads(state, side, rand, material, wrappedData, renderType);
		}

		BakedModel model = getModelOf(material);
		List<BakedQuad> templateQuads = model.getQuads(material, side, rand, wrappedData, renderType);
		int size = templateQuads.size();

		List<BakedQuad> quads = new ArrayList<>();

		Vec3 normal = Vec3.atLowerCornerOf(facing.getNormal());
		Vec3 normalScaled14 = normal.scale(14 / 16f);

		// 2 Pieces
		for (boolean front : Iterate.trueAndFalse) {
			Vec3 normalScaledN13 = normal.scale(front ? 0 : -13 / 16f);
			float contract = 16 - (front ? 1 : 2);
			AABB bb = CUBE_AABB.contract(normal.x * contract / 16, normal.y * contract / 16, normal.z * contract / 16);
			if (!front)
				bb = bb.move(normalScaled14);

			for (int i = 0; i < size; i++) {
				BakedQuad quad = templateQuads.get(i);
				Direction direction = quad.getDirection();

				if (front && direction == facing)
					continue;
				if (!front && direction == facing.getOpposite())
					continue;

				quads.add(BakedQuadHelper.cloneWithCustomGeometry(quad,
					BakedModelHelper.cropAndMove(quad.getVertices(), quad.getSprite(), bb, normalScaledN13)));
			}

		}

		return quads;
	}

}
