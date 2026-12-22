package com.simibubi.create.foundation.item;

import javax.annotation.Nullable;

import com.akashic.modern.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.entity.AbstractClientPlayer;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.item.ItemStack;

public interface CustomArmPoseItem extends com.akashic.modern.client.model.ArmPoseItem {
	@Nullable
	ArmPose getArmPose(ItemStack stack, AbstractClientPlayer player, InteractionHand hand);
}
