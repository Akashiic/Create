package com.akashic.modern.mixin.client;

import net.minecraft.client.renderer.entity.RendererLivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.client.EntityOutline;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/** Quem está invisível e brilha aparece pelo contorno. */
@Mixin(RendererLivingEntity.class)
public abstract class RendererLivingEntityMixin {

    @ModifyExpressionValue(
        method = "renderModel",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;isInvisible()Z"))
    private boolean create$showOutline(boolean invisible) {
        return invisible && !EntityOutline.isDrawing();
    }
}
