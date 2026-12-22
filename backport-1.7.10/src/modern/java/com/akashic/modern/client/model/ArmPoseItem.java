package com.akashic.modern.client.model;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

import com.akashic.modern.client.model.HumanoidModel.ArmPose;
import com.akashic.modern.world.InteractionHand;

/** Item que muda os braços de quem o segura. */
public interface ArmPoseItem {

    /** @return a pose, ou {@code null} para a comum */
    ArmPose getArmPose(ItemStack stack, AbstractClientPlayer player, InteractionHand hand);

    /** Chamado depois que o modelo calculou a pose do 1.7.10, que não conhece {@link ArmPose#CROSSBOW_HOLD}. */
    static void apply(AbstractClientPlayer player, ModelBiped model, float age) {
        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty() || !(stack.getItem() instanceof ArmPoseItem item)
            || item.getArmPose(stack, player, InteractionHand.MAIN_HAND) != ArmPose.CROSSBOW_HOLD) return;
        float breath = MathHelper.sin(age * 0.067F) * 0.05F;
        float sway = MathHelper.cos(age * 0.09F) * 0.05F + 0.05F;
        float bend = model.isSneak ? 0.4F : 0;
        model.bipedRightArm.rotateAngleX = model.bipedHead.rotateAngleX - (float) Math.PI / 2 + 0.1F + bend + breath;
        model.bipedRightArm.rotateAngleY = model.bipedHead.rotateAngleY - 0.3F;
        model.bipedRightArm.rotateAngleZ = sway;
        model.bipedLeftArm.rotateAngleX = model.bipedHead.rotateAngleX - 1.5F + bend - breath;
        model.bipedLeftArm.rotateAngleY = model.bipedHead.rotateAngleY + 0.6F;
        model.bipedLeftArm.rotateAngleZ = -sway;
    }
}
