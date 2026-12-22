package com.simibubi.create.foundation.item;

import javax.annotation.Nullable;

import com.akashic.modern.client.model.HumanoidModel.ArmPose;
import com.akashic.modern.client.player.AbstractClientPlayer;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.item.ItemStack;

public interface CustomArmPoseItem {
	@Nullable
	ArmPose getArmPose(ItemStack stack, AbstractClientPlayer player, InteractionHand hand);
}
