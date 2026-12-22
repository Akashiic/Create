package com.akashic.modern.client.renderer.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.model.EntityModel;
import com.akashic.modern.client.model.LegacyModels;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.entity.layers.RenderLayer;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import com.akashic.modern.neoforge.client.event.EntityRenderersEvent;
import com.akashic.modern.neoforged.fml.ModLoader;

/** Um renderizador de criaturas do 1.7.10 que aceita camadas. */
public class LivingEntityRenderer<T extends EntityLivingBase, M extends EntityModel<T>> extends LegacyEntityRenderer<T>
    implements RenderLayerParent<T, M> {

    private static final MultiBufferSource.BufferSource BUFFER = MultiBufferSource.immediate();

    protected final List<RenderLayer<T, M>> layers = new ArrayList<>();

    protected LivingEntityRenderer(RendererLivingEntity legacy) {
        super(legacy);
    }

    /** Alguns renderizadores do 1.7.10 trocam de modelo entre uma criatura e outra. */
    @Override
    @SuppressWarnings("unchecked")
    public M getModel() {
        return (M) LegacyModels.of(((RendererLivingEntity) legacy).modern$getModel());
    }

    public final boolean addLayer(RenderLayer<T, M> layer) {
        return layers.add(layer);
    }

    private static boolean layersAdded;

    /** Chamado pelo mixin de RendererLivingEntity, com o OpenGL no espaço do modelo e o modelo na pose certa. */
    public static void renderLayers(RendererLivingEntity renderer, EntityLivingBase entity, float limbSwing,
        float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        // O FML só entrega os renderizadores dos mods depois do último evento de carregamento.
        if (!layersAdded) {
            layersAdded = true;
            ModLoader.postEvent(new EntityRenderersEvent.AddLayers());
        }
        if (EntityRenderDispatcher.INSTANCE.findWrapped(renderer) instanceof LivingEntityRenderer<?, ?> living
            && !living.layers.isEmpty())
            living.drawLayers(entity, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
    }

    @SuppressWarnings("unchecked")
    private void drawLayers(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTick,
        float ageInTicks, float netHeadYaw, float headPitch) {
        int light = (int) OpenGlHelper.lastBrightnessX | (int) OpenGlHelper.lastBrightnessY << 16;
        getModel().pull();
        try {
            for (RenderLayer<T, M> layer : layers) layer.render(
                new PoseStack(),
                BUFFER,
                light,
                (T) entity,
                limbSwing,
                limbSwingAmount,
                partialTick,
                ageInTicks,
                netHeadYaw,
                headPitch);
        } finally {
            BUFFER.endBatch();
        }
    }

    /** O vermelho de quem levou dano, que o 1.7.10 desenha por fora. */
    public static int getOverlayCoords(EntityLivingBase entity, float whiteness) {
        return OverlayTexture.NO_OVERLAY;
    }
}
