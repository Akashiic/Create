package com.akashic.modern.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.model.geom.ModelPart;
import com.akashic.modern.client.model.geom.PartPose;
import com.akashic.modern.world.entity.HumanoidArm;

/** Modelo com forma de gente. */
public class HumanoidModel<T extends EntityLivingBase> extends AgeableListModel<T> {

    /** Chamados em volta da pose de cada jogador, com o modelo que vai ser desenhado. */
    public static final List<BiConsumer<EntityPlayer, HumanoidModel<?>>> BEFORE_SETUP = new ArrayList<>();
    public static final List<BiConsumer<EntityPlayer, HumanoidModel<?>>> AFTER_SETUP = new ArrayList<>();

    public final ModelPart head;
    public final ModelPart hat;
    public final ModelPart body;
    public final ModelPart rightArm;
    public final ModelPart leftArm;
    public final ModelPart rightLeg;
    public final ModelPart leftLeg;
    public ArmPose leftArmPose = ArmPose.EMPTY;
    public ArmPose rightArmPose = ArmPose.EMPTY;
    public boolean crouching;
    public float swimAmount;

    private final ModelBiped biped;

    public HumanoidModel(ModelBiped legacy) {
        this(
            legacy,
            part(legacy.bipedHead, 0, 0),
            part(legacy.bipedHeadwear, 0, 0),
            part(legacy.bipedBody, 0, 0),
            part(legacy.bipedRightArm, -5, 2),
            part(legacy.bipedLeftArm, 5, 2),
            part(legacy.bipedRightLeg, -1.9F, 12),
            part(legacy.bipedLeftLeg, 1.9F, 12));
    }

    private HumanoidModel(ModelBiped legacy, ModelPart head, ModelPart hat, ModelPart body, ModelPart rightArm,
        ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        super(legacy, true, 16, 0, List.of(head), List.of(body, rightArm, leftArm, rightLeg, leftLeg, hat));
        this.biped = legacy;
        this.head = head;
        this.hat = hat;
        this.body = body;
        this.rightArm = rightArm;
        this.leftArm = leftArm;
        this.rightLeg = rightLeg;
        this.leftLeg = leftLeg;
    }

    /** O modelo pode ter sido desenhado antes, então a pose de repouso não sai dele. */
    static ModelPart part(net.minecraft.client.model.ModelRenderer legacy, float x, float y) {
        ModelPart part = ModelPart.of(legacy);
        part.setInitialPose(PartPose.offset(x, y, 0));
        return part;
    }

    @Override
    public void pull() {
        super.pull();
        crouching = biped.isSneak;
        rightArmPose = ArmPose.of(biped.heldItemRight, biped.aimedBow);
        leftArmPose = ArmPose.of(biped.heldItemLeft, false);
    }

    @Override
    public void push() {
        super.push();
        biped.isSneak = crouching;
        biped.heldItemRight = rightArmPose.legacy;
        biped.heldItemLeft = leftArmPose.legacy;
        biped.aimedBow = rightArmPose == ArmPose.BOW_AND_ARROW;
    }

    public void copyPropertiesTo(HumanoidModel<T> other) {
        super.copyPropertiesTo(other);
        other.leftArmPose = leftArmPose;
        other.rightArmPose = rightArmPose;
        other.crouching = crouching;
        other.head.copyFrom(head);
        other.hat.copyFrom(hat);
        other.body.copyFrom(body);
        other.rightArm.copyFrom(rightArm);
        other.leftArm.copyFrom(leftArm);
        other.rightLeg.copyFrom(rightLeg);
        other.leftLeg.copyFrom(leftLeg);
    }

    public void setAllVisible(boolean visible) {
        for (ModelPart part : parts()) part.visible = visible;
    }

    public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
        getArm(arm).translateAndRotate(poseStack);
    }

    protected ModelPart getArm(HumanoidArm arm) {
        return arm == HumanoidArm.LEFT ? leftArm : rightArm;
    }

    public ModelPart getHead() {
        return head;
    }

    /** O que o braço faz com o que segura. O 1.7.10 só conhece estes. */
    public enum ArmPose {

        EMPTY(0),
        ITEM(1),
        BLOCK(3),
        BOW_AND_ARROW(1),
        /** Os dois braços à frente, apontando para onde a cabeça olha. Veja {@link ArmPoseItem}. */
        CROSSBOW_HOLD(1);

        private final int legacy;

        ArmPose(int legacy) {
            this.legacy = legacy;
        }

        static ArmPose of(int legacy, boolean bow) {
            if (bow) return BOW_AND_ARROW;
            return legacy == 0 ? EMPTY : legacy == 3 ? BLOCK : ITEM;
        }

        public boolean isTwoHanded() {
            return this == BOW_AND_ARROW || this == CROSSBOW_HOLD;
        }
    }
}
