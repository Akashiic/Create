package com.akashic.modern.client.resources.model;

import java.util.List;
import java.util.Random;
import java.util.Set;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.block.model.ItemTransforms;
import com.akashic.modern.client.renderer.ChunkLayer;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.level.block.state.BlockState;

/** Modelo pronto para desenhar. Precisa ser seguro entre threads: a Angelica monta os chunks em paralelo. */
public interface BakedModel {

    /**
     * @param side  face do bloco cujos quads somem quando o vizinho a cobre, ou {@code null} para os que nunca somem
     * @param layer camada pedida, ou {@code null} para todas
     */
    List<BakedQuad> getQuads(BlockState state, Direction side, Random random, ModelData data, ChunkLayer layer);

    /** Camadas que este modelo usa; o desenho pede os quads uma vez para cada. */
    default Set<ChunkLayer> getLayers(BlockState state, ModelData data) {
        return Set.of(ChunkLayer.DEFAULT);
    }

    default List<BakedQuad> getQuads(BlockState state, Direction side, Random random) {
        return getQuads(state, side, random, ModelData.EMPTY, null);
    }

    /** Calcula, na posição, o que {@link #getQuads} vai precisar saber do mundo. */
    default ModelData getModelData(IBlockAccess level, BlockPos pos, BlockState state, ModelData data) {
        return data;
    }

    boolean useAmbientOcclusion();

    boolean isGui3d();

    boolean usesBlockLight();

    TextureAtlasSprite getParticleIcon();

    default TextureAtlasSprite getParticleIcon(ModelData data) {
        return getParticleIcon();
    }

    ItemTransforms getTransforms();

    /** Troca o modelo conforme a pilha (as "overrides" do JSON). */
    default BakedModel resolve(ItemStack stack) {
        return this;
    }
}
