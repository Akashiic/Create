package com.akashic.modern.mixin.client;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.entity.PortEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

/** O contorno do F3+B supõe que a caixa é quadrada e centrada na entidade, o que no port nem sempre vale. */
@Mixin(RenderManager.class)
public abstract class RenderManagerMixin {

    @ModifyExpressionValue(
        method = "renderDebugBoundingBox",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/AxisAlignedBB;getBoundingBox(DDDDDD)Lnet/minecraft/util/AxisAlignedBB;"))
    private AxisAlignedBB create$realBox(AxisAlignedBB box, @Local(argsOnly = true) Entity entity,
        @Local(argsOnly = true, ordinal = 0) double x, @Local(argsOnly = true, ordinal = 1) double y,
        @Local(argsOnly = true, ordinal = 2) double z) {
        return entity instanceof PortEntity
            ? entity.boundingBox.getOffsetBoundingBox(x - entity.posX, y - entity.posY, z - entity.posZ)
            : box;
    }
}
