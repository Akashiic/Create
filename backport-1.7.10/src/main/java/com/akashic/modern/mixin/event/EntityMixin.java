package com.akashic.modern.mixin.event;

import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.tick.EntityTickEvent;
import com.akashic.modern.neoforge.internal.EntityHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Eventos de montar, de descer e do tique de quem está montado. */
@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "mountEntity", at = @At("HEAD"), cancellable = true)
    private void create$askToRide(Entity vehicle, CallbackInfo ci) {
        if (!EntityHooks.mayRide((Entity) (Object) this, vehicle)) ci.cancel();
    }

    @WrapOperation(
        method = "updateRidden",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;onUpdate()V"))
    private void create$tickRiding(Entity entity, Operation<Void> original) {
        if (NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity))
            .isCanceled()) return;
        original.call(entity);
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(entity));
    }
}
