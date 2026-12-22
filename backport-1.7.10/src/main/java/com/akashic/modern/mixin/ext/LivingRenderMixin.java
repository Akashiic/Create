package com.akashic.modern.mixin.ext;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.client.renderer.entity.LivingEntityRenderer;
import com.akashic.modern.client.renderer.entity.layers.HumanoidArmorLayer;
import com.akashic.modern.ext.LivingRenderExt;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Acrescenta {@link LivingRenderExt} à classe do jogo, e desenha as camadas e as peças de armadura do port. */
@Mixin(RendererLivingEntity.class)
public abstract class LivingRenderMixin implements LivingRenderExt {

    @Unique
    private static final String CREATE$DRAW = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V";

    @Unique
    private static final EquipmentSlot[] CREATE$ARMOR_PASSES = { EquipmentSlot.HEAD, EquipmentSlot.CHEST,
        EquipmentSlot.LEGS, EquipmentSlot.FEET };

    @Shadow
    protected ModelBase mainModel;

    /** Movimento das pernas, idade e giro da cabeça com que o modelo foi desenhado. */
    @Unique
    private final float[] create$pose = new float[5];

    @Override
    public ModelBase modern$getModel() {
        return mainModel;
    }

    @WrapOperation(
        method = CREATE$DRAW,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;renderModel(Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V"))
    private void create$rememberPose(RendererLivingEntity self, EntityLivingBase entity, float limbSwing,
        float limbSwingAmount, float age, float yaw, float pitch, float scale, Operation<Void> original) {
        create$pose[0] = limbSwing;
        create$pose[1] = limbSwingAmount;
        create$pose[2] = age;
        create$pose[3] = yaw;
        create$pose[4] = pitch;
        original.call(self, entity, limbSwing, limbSwingAmount, age, yaw, pitch, scale);
    }

    @WrapOperation(
        method = CREATE$DRAW,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;renderEquippedItems(Lnet/minecraft/entity/EntityLivingBase;F)V"))
    private void create$drawLayers(RendererLivingEntity self, EntityLivingBase entity, float partialTick,
        Operation<Void> original) {
        // O modelo guarda uma pose só, e o desenho de um item pode mudá-la; o que vamos passar já está guardado aqui.
        float swing = create$pose[0], amount = create$pose[1], age = create$pose[2], yaw = create$pose[3],
            pitch = create$pose[4];
        original.call(self, entity, partialTick);
        LivingEntityRenderer.renderLayers(self, entity, swing, amount, partialTick, age, yaw, pitch);
    }

    @WrapOperation(
        method = CREATE$DRAW,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;shouldRenderPass(Lnet/minecraft/entity/EntityLivingBase;IF)I"))
    private int create$drawCustomArmor(RendererLivingEntity self, EntityLivingBase entity, int pass, float partialTick,
        Operation<Integer> original) {
        if (HumanoidArmorLayer.renderCustomPiece(self, entity, CREATE$ARMOR_PASSES[pass], create$armor(entity, pass)))
            return -1;
        return original.call(self, entity, pass, partialTick);
    }

    @Unique
    private static ItemStack create$armor(EntityLivingBase entity, int pass) {
        if (entity instanceof EntityPlayer player) return player.inventory.armorItemInSlot(3 - pass);
        return entity instanceof EntityLiving mob ? mob.func_130225_q(3 - pass) : null;
    }
}
