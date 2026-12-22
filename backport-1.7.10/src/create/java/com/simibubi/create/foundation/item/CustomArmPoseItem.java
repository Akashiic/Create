package com.simibubi.create.foundation.item;

import javax.annotation.Nullable;

import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.player.AbstractClientPlayer;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.item.ItemStack;

public interface CustomArmPoseItem {
	@Nullable
	ArmPose getArmPose(ItemStack stack, AbstractClientPlayer player, InteractionHand hand);
}
