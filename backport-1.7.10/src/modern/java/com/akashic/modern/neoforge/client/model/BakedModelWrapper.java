package com.akashic.modern.neoforge.client.model;

import java.util.List;
import java.util.Random;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.block.model.ItemTransforms;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.ChunkRenderTypeSet;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.akashic.modern.world.level.block.state.BlockState;

/** Modelo que repassa tudo a outro; as subclasses mudam só o que precisam. */
public abstract class BakedModelWrapper<T extends BakedModel> implements BakedModel {

    protected final T originalModel;

    public BakedModelWrapper(T originalModel) {
        this.originalModel = originalModel;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, Random random, ModelData data, RenderType type) {
        return originalModel.getQuads(state, side, random, data, type);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, Random random, ModelData data) {
        return originalModel.getRenderTypes(state, random, data);
    }

    @Override
    public ModelData getModelData(IBlockAccess level, BlockPos pos, BlockState state, ModelData data) {
        return originalModel.getModelData(level, pos, state, data);
    }

    @Override
    public boolean useAmbientOcclusion() {
        return originalModel.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return originalModel.isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return originalModel.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return originalModel.isCustomRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return originalModel.getParticleIcon();
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        return originalModel.getParticleIcon(data);
    }

    @Override
    public ItemTransforms getTransforms() {
        return originalModel.getTransforms();
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
        return originalModel.applyTransform(context, poseStack, leftHand);
    }

    @Override
    public BakedModel resolve(ItemStack stack) {
        // Quando a pilha não pede outro modelo quem vale é este, e não o original.
        BakedModel resolved = originalModel.resolve(stack);
        return resolved == originalModel ? this : resolved;
    }
}
