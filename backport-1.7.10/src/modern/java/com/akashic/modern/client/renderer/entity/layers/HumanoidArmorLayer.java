package com.akashic.modern.client.renderer.entity.layers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.model.HumanoidModel;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.entity.EntityRenderDispatcher;
import com.akashic.modern.client.renderer.entity.LivingEntityRenderer;
import com.akashic.modern.client.renderer.entity.RenderLayerParent;
import com.akashic.modern.world.entity.EquipmentSlot;

/**
 * A armadura de quem tem forma de gente. Quem a desenha é o 1.7.10; esta classe existe para as peças que se desenham
 * sozinhas, inscritas em {@link #CUSTOM_PIECES}.
 */
public final class HumanoidArmorLayer<T extends EntityLivingBase, M extends HumanoidModel<T>, A extends HumanoidModel<T>>
    extends RenderLayer<T, M> {

    public static final Map<String, ResourceLocation> ARMOR_LOCATION_CACHE = new HashMap<>();

    public static final List<CustomPiece> CUSTOM_PIECES = new ArrayList<>();

    private static final MultiBufferSource.BufferSource BUFFER = MultiBufferSource.immediate();

    @FunctionalInterface
    public interface CustomPiece {

        /** @return verdadeiro se a peça foi desenhada, e então o 1.7.10 não a desenha */
        boolean render(HumanoidArmorLayer<?, ?, ?> layer, PoseStack poseStack, MultiBufferSource buffer,
            EntityLivingBase entity, EquipmentSlot slot, int light, HumanoidModel<?> model, ItemStack stack);
    }

    /** Item de armadura que se desenha sozinho. */
    public interface SelfDrawn {

        void renderArmorPiece(HumanoidArmorLayer<?, ?, ?> layer, PoseStack poseStack, MultiBufferSource buffer,
            EntityLivingBase entity, EquipmentSlot slot, int light, HumanoidModel<?> model, ItemStack stack);
    }

    private final A innerModel;
    private final A outerModel;

    public HumanoidArmorLayer(RenderLayerParent<T, M> renderer, A innerModel, A outerModel) {
        super(renderer);
        this.innerModel = innerModel;
        this.outerModel = outerModel;
    }

    /** O que veste as pernas, mais justo. */
    public A innerModel() {
        return innerModel;
    }

    public A outerModel() {
        return outerModel;
    }

    public void setPartVisibility(HumanoidModel<?> model, EquipmentSlot slot) {
        model.setAllVisible(false);
        switch (slot) {
            case HEAD -> model.head.visible = model.hat.visible = true;
            case CHEST -> model.body.visible = model.rightArm.visible = model.leftArm.visible = true;
            case LEGS -> model.body.visible = model.rightLeg.visible = model.leftLeg.visible = true;
            case FEET -> model.rightLeg.visible = model.leftLeg.visible = true;
            default -> {}
        }
    }

    /** O 1.7.10 já desenhou a armadura quando as camadas são chamadas. */
    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int light, T entity, float limbSwing,
        float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {}

    /** Chamado pelos mixins no lugar em que o 1.7.10 escolhe o modelo de cada peça. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static boolean renderCustomPiece(RendererLivingEntity renderer, EntityLivingBase entity, EquipmentSlot slot,
        ItemStack stack) {
        if (stack == null || CUSTOM_PIECES.isEmpty() && !(stack.getItem() instanceof SelfDrawn)) return false;
        if (!(EntityRenderDispatcher.INSTANCE.findWrapped(renderer) instanceof LivingEntityRenderer living)
            || !(living.getModel() instanceof HumanoidModel model)) return false;
        model.pull();
        HumanoidArmorLayer layer = new HumanoidArmorLayer(living, Models.INNER, Models.OUTER);
        int light = (int) OpenGlHelper.lastBrightnessX | (int) OpenGlHelper.lastBrightnessY << 16;
        try {
            if (stack.getItem() instanceof SelfDrawn item) {
                item.renderArmorPiece(layer, new PoseStack(), BUFFER, entity, slot, light, model, stack);
                return true;
            }
            for (CustomPiece piece : CUSTOM_PIECES)
                if (piece.render(layer, new PoseStack(), BUFFER, entity, slot, light, model, stack)) return true;
            return false;
        } finally {
            BUFFER.endBatch();
        }
    }

    /** Criados só quando a primeira peça aparece. */
    private static final class Models {

        static final HumanoidModel<?> INNER = new HumanoidModel<>(new ModelBiped(0.5F));
        static final HumanoidModel<?> OUTER = new HumanoidModel<>(new ModelBiped(1));
    }
}
