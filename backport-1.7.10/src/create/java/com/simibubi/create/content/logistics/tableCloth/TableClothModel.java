package com.simibubi.create.content.logistics.tableCloth;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.foundation.model.BakedModelWrapperWithData;
import com.simibubi.create.foundation.model.BakedQuadHelper;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.SpriteShiftEntry;
import net.createmod.catnip.data.Iterate;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import java.util.Random;
import net.minecraft.world.IBlockAccess;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.neoforge.client.model.data.ModelData.Builder;
import com.akashic.modern.neoforge.client.model.data.ModelProperty;
import com.akashic.modern.world.level.block.BlockLogic;

public class TableClothModel extends BakedModelWrapperWithData {

	private static final ModelProperty<CullData> CULL_PROPERTY = new ModelProperty<>();

	private static final Map<TableClothBlock, List<List<BakedQuad>>> CORNERS = new HashMap<>();

	public TableClothModel(BakedModel originalModel) {
		super(originalModel);
	}

	public static void reload() {
		CORNERS.clear();
	}

	@Override
	public boolean useAmbientOcclusion() {
		return false;
	}

	private List<BakedQuad> getCorner(TableClothBlock block, int corner, Random rand,
		@Nullable RenderType renderType) {
		if (!CORNERS.containsKey(block)) {
			TextureAtlasSprite targetSprite = getParticleIcon(ModelData.EMPTY);
			List<List<BakedQuad>> list = new ArrayList<>();

			for (PartialModel pm : List.of(AllPartialModels.TABLE_CLOTH_SW, AllPartialModels.TABLE_CLOTH_NW,
				AllPartialModels.TABLE_CLOTH_NE, AllPartialModels.TABLE_CLOTH_SE))
				list.add(getCornerQuads(rand, renderType, targetSprite, pm));

			CORNERS.put(block, list);
		}

		return CORNERS.get(block)
			.get(corner);
	}

	private List<BakedQuad> getCornerQuads(Random rand, RenderType renderType, TextureAtlasSprite targetSprite,
		PartialModel pm) {
		List<BakedQuad> quads = new ArrayList<>();

		for (BakedQuad quad : pm.get()
			.getQuads(null, null, rand, ModelData.EMPTY, renderType)) {
			TextureAtlasSprite original = quad.getSprite();
			BakedQuad newQuad = BakedQuadHelper.clone(quad);
			int[] vertexData = newQuad.getVertices();
			for (int vertex = 0; vertex < 4; vertex++) {
				BakedQuadHelper.setU(vertexData, vertex, targetSprite
					.getU(SpriteShiftEntry.getUnInterpolatedU(original, BakedQuadHelper.getU(vertexData, vertex))));
				BakedQuadHelper.setV(vertexData, vertex, targetSprite
					.getV(SpriteShiftEntry.getUnInterpolatedV(original, BakedQuadHelper.getV(vertexData, vertex))));
			}
			quads.add(newQuad);
		}

		return quads;
	}

	@Override
	protected Builder gatherModelData(Builder builder, IBlockAccess world, BlockPos pos, BlockState state,
									  ModelData blockEntityData) {
		List<Direction> culledSides = new ArrayList<>();
		for (Direction side : Iterate.horizontalDirections)
			if (!BlockLogic.shouldRenderFace(state, world, pos, side, pos.relative(side)))
				culledSides.add(side);
		if (culledSides.isEmpty())
			return builder;
		return builder.with(CULL_PROPERTY, new CullData(EnumSet.copyOf(culledSides)));
	}

	@Override
	public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
											 Random rand, ModelData extraData, @Nullable RenderType renderType) {
		List<BakedQuad> mainQuads = super.getQuads(state, side, rand, extraData, renderType);
		if (side == null || side.getAxis() == Axis.Y)
			return mainQuads;

		CullData cullData = extraData.get(CULL_PROPERTY);
		if (cullData != null && cullData.culled()
			.contains(side.getClockWise()))
			return mainQuads;
		if (state == null || !(state.getBlock() instanceof TableClothBlock dcb))
			return mainQuads;

		List<BakedQuad> copyOf = new ArrayList<>(mainQuads);
		copyOf.addAll(getCorner(dcb, side.get2DDataValue(), rand, renderType));
		return copyOf;
	}

	private static record CullData(EnumSet<Direction> culled) {
	}

}
