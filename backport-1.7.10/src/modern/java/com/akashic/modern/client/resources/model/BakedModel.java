package com.akashic.modern.client.resources.model;

import java.util.List;
import java.util.Random;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.block.model.ItemTransforms;
import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.ItemBlockRenderTypes;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.Sheets;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.ChunkRenderTypeSet;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.neoforge.common.util.TriState;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.akashic.modern.world.level.block.state.BlockState;

/** Modelo pronto para desenhar. Precisa ser seguro entre threads: a Angelica monta os chunks em paralelo. */
public interface BakedModel {

    /**
     * @param side  face do bloco cujos quads somem quando o vizinho a cobre, ou {@code null} para os que nunca somem
     * @param type  camada pedida, ou {@code null} para todas
     */
    List<BakedQuad> getQuads(BlockState state, Direction side, Random random, ModelData data, RenderType type);

    /** Camadas que este modelo usa; o desenho pede os quads uma vez para cada. */
    default ChunkRenderTypeSet getRenderTypes(BlockState state, Random random, ModelData data) {
        return ItemBlockRenderTypes.getRenderLayers(state);
    }

    /** Tipos com que o item é desenhado. */
    default List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
        return List.of(Sheets.translucentCullBlockSheet());
    }

    /** Modelos desenhados um sobre o outro para o item. */
    default List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
        return List.of(this);
    }

    default List<BakedQuad> getQuads(BlockState state, Direction side, Random random) {
        return getQuads(state, side, random, ModelData.EMPTY, null);
    }

    /** Calcula, na posição, o que {@link #getQuads} vai precisar saber do mundo. */
    default ModelData getModelData(IBlockAccess level, BlockPos pos, BlockState state, ModelData data) {
        return data;
    }

    boolean useAmbientOcclusion();

    /** @param type nulo para todas as camadas */
    default TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType type) {
        return useAmbientOcclusion() ? TriState.DEFAULT : TriState.FALSE;
    }

    boolean isGui3d();

    boolean usesBlockLight();

    /** Verdadeiro para itens desenhados por código, e não pelas faces do modelo. */
    default boolean isCustomRenderer() {
        return false;
    }

    TextureAtlasSprite getParticleIcon();

    default TextureAtlasSprite getParticleIcon(ModelData data) {
        return getParticleIcon();
    }

    ItemTransforms getTransforms();

    /** Aplica à pose a posição do modelo no contexto e devolve o modelo a desenhar. */
    default BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
        getTransforms().getTransform(context)
            .apply(leftHand, poseStack);
        return this;
    }

    /** Troca o modelo conforme a pilha (as "overrides" do JSON). */
    default BakedModel resolve(ItemStack stack) {
        return this;
    }
}
