package com.simibubi.create.foundation.item;

import java.util.Map;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.foundation.mixin.accessor.HumanoidArmorLayerAccessor;

import com.akashic.modern.client.model.HumanoidModel;
import com.akashic.modern.client.model.Model;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.entity.layers.HumanoidArmorLayer;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import com.akashic.modern.world.entity.EquipmentSlot;
import net.minecraft.entity.EntityLivingBase;
import com.akashic.modern.world.item.ArmorItem;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public interface LayeredArmorItem extends CustomRenderedArmorItem {
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	@Override
	default void renderArmorPiece(HumanoidArmorLayer<?, ?, ?> layer, PoseStack poseStack,
								  MultiBufferSource bufferSource, EntityLivingBase entity, EquipmentSlot slot, int light,
								  HumanoidModel<?> originalModel, ItemStack stack) {
		if (!(stack.getItem() instanceof ArmorItem item)) {
			return;
		}
		if (!item.canEquip(stack, slot, entity)) {
			return;
		}

		HumanoidArmorLayerAccessor accessor = (HumanoidArmorLayerAccessor) layer;
		Map<String, ResourceLocation> locationCache = HumanoidArmorLayerAccessor.create$getArmorLocationCache();
		boolean glint = stack.hasFoil();

		HumanoidModel<?> innerModel = accessor.create$getInnerModel();
		layer.getParentModel().copyPropertiesTo((HumanoidModel) innerModel);
		accessor.create$callSetPartVisibility(innerModel, slot);
		String locationStr2 = getArmorTextureLocation(entity, slot, stack, 2);
		ResourceLocation location2 = locationCache.computeIfAbsent(locationStr2, ResourceLocation::parse);
		renderModel(poseStack, bufferSource, light, item, innerModel, glint, -1, location2);

		HumanoidModel<?> outerModel = accessor.create$getOuterModel();
		layer.getParentModel().copyPropertiesTo((HumanoidModel) outerModel);
		accessor.create$callSetPartVisibility(outerModel, slot);
		String locationStr1 = getArmorTextureLocation(entity, slot, stack, 1);
		ResourceLocation location1 = locationCache.computeIfAbsent(locationStr1, ResourceLocation::parse);
		renderModel(poseStack, bufferSource, light, item, outerModel, glint, -1, location1);
	}

	// from HumanoidArmorLayer.renderModel
	private void renderModel(PoseStack poseStack, MultiBufferSource bufferSource, int light, ArmorItem item,
							 Model model, boolean glint, int color, ResourceLocation armorResource) {
		VertexConsumer vertexconsumer = bufferSource.getBuffer(RenderType.armorCutoutNoCull(armorResource));
		model.renderToBuffer(poseStack, vertexconsumer, light, OverlayTexture.NO_OVERLAY, color);
		if (glint)
			model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.armorEntityGlint()), light, OverlayTexture.NO_OVERLAY);
	}

	String getArmorTextureLocation(EntityLivingBase entity, EquipmentSlot slot, ItemStack stack, int layer);
}
