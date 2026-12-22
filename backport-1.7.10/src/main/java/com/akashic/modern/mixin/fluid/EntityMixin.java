package com.akashic.modern.mixin.fluid;

import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.world.entity.FluidContact;

/** Confere os fluidos do port junto com a água. */
@Mixin(Entity.class)
public abstract class EntityMixin implements FluidContact.Holder {

    @Unique
    private FluidContact create$fluidContact;

    @Override
    public FluidContact port$fluidContact() {
        if (create$fluidContact == null) create$fluidContact = new FluidContact((Entity) (Object) this);
        return create$fluidContact;
    }

    @Inject(
        method = "onEntityUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;handleWaterMovement()Z"))
    private void create$touchFluids(CallbackInfo ci) {
        port$fluidContact().update();
    }
}
