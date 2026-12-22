package com.akashic.modern.mixin.client;

import java.util.List;
import java.util.function.BiConsumer;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.model.ArmPoseItem;
import com.akashic.modern.client.model.HumanoidModel;
import com.akashic.modern.client.model.LegacyModels;

/** Deixa o port mexer na pose dos jogadores. */
@Mixin(ModelBiped.class)
public abstract class ModelBipedMixin {

    @Inject(method = "setRotationAngles", at = @At("HEAD"))
    private void create$beforeSetup(float limbSwing, float limbSwingAmount, float age, float yaw, float pitch,
        float scale, Entity entity, CallbackInfo ci) {
        create$run(HumanoidModel.BEFORE_SETUP, entity);
    }

    @Inject(method = "setRotationAngles", at = @At("RETURN"))
    private void create$afterSetup(float limbSwing, float limbSwingAmount, float age, float yaw, float pitch,
        float scale, Entity entity, CallbackInfo ci) {
        if (entity instanceof AbstractClientPlayer player)
            ArmPoseItem.apply(player, (ModelBiped) (Object) this, age);
        create$run(HumanoidModel.AFTER_SETUP, entity);
    }

    @Unique
    private void create$run(List<BiConsumer<EntityPlayer, HumanoidModel<?>>> hooks, Entity entity) {
        if (hooks.isEmpty() || !(entity instanceof EntityPlayer player)) return;
        HumanoidModel<?> model = (HumanoidModel<?>) LegacyModels.of((ModelBiped) (Object) this);
        model.pull();
        for (BiConsumer<EntityPlayer, HumanoidModel<?>> hook : hooks) hook.accept(player, model);
        model.push();
    }
}
