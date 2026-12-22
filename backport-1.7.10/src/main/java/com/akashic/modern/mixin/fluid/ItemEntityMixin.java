package com.akashic.modern.mixin.fluid;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.entity.FluidContact;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Itens soltos boiam nos fluidos do port. */
@Mixin(EntityItem.class)
public abstract class ItemEntityMixin extends Entity {

    private static final double create$GRAVITY = 0.03999999910593033;

    private ItemEntityMixin(World world) {
        super(world);
    }

    @WrapOperation(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityItem;moveEntity(DDD)V", ordinal = 0))
    private void create$float(EntityItem self, double x, double y, double z, Operation<Void> original) {
        if (noClip || !FluidContact.of(self)
            .floats()) {
            original.call(self, x, y, z);
            return;
        }
        // O peso já foi somado neste tique; na superfície quem manda é o empuxo.
        double lift = motionY + create$GRAVITY;
        motionX *= 0.99;
        motionY = lift < 0.06 ? lift + 5.0E-4 : lift;
        motionZ *= 0.99;
        original.call(self, motionX, motionY, motionZ);
    }
}
