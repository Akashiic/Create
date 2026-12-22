package com.simibubi.create.foundation.item;

import com.akashic.modern.blaze3d.vertex.PoseStack;

import com.akashic.modern.client.model.HumanoidModel;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.entity.layers.HumanoidArmorLayer;
import com.akashic.modern.world.entity.EquipmentSlot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public interface CustomRenderedArmorItem extends HumanoidArmorLayer.SelfDrawn {
	@SideOnly(Side.CLIENT)
	void renderArmorPiece(HumanoidArmorLayer<?, ?, ?> layer, PoseStack poseStack, MultiBufferSource bufferSource, EntityLivingBase entity, EquipmentSlot slot, int light, HumanoidModel<?> originalModel, ItemStack stack);
}
