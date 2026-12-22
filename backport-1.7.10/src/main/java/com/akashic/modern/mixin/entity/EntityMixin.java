package com.akashic.modern.mixin.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.world.entity.PortEntity;
import com.akashic.modern.world.entity.Riding;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/**
 * Faz as entidades do jogo montarem nas do port, e as do port nas do jogo, pelas regras modernas. A prioridade deixa os
 * eventos perguntarem antes se alguém é contra.
 */
@Mixin(value = Entity.class, priority = 1100)
public abstract class EntityMixin {

    @Shadow
    public Entity ridingEntity;

    @Shadow
    public Entity riddenByEntity;

    @Inject(method = "mountEntity", at = @At("HEAD"), cancellable = true)
    private void create$ride(Entity vehicle, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (vehicle instanceof PortEntity) {
            Riding.attach(self, vehicle);
            ci.cancel();
        } else if (ridingEntity instanceof PortEntity) {
            if (vehicle == null && self instanceof EntityLivingBase living) Riding.dismount(living);
            else Riding.detach(self);
            // Para trocar de veículo, o jogo continua daqui.
            if (vehicle == null) ci.cancel();
        }
    }

    @WrapOperation(
        method = "updateRidden",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;updateRiderPosition()V"))
    private void create$position(Entity vehicle, Operation<Void> original) {
        Entity self = (Entity) (Object) this;
        if (Riding.isModern(self)) Riding.positionRider(vehicle, self);
        else original.call(vehicle);
    }

    /** O veículo do 1.7.10 vira o passageiro junto; o moderno não. */
    @Inject(
        method = "updateRidden",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;updateRiderPosition()V",
            shift = At.Shift.AFTER),
        cancellable = true)
    private void create$keepLooking(CallbackInfo ci) {
        if (Riding.isModern((Entity) (Object) this)) ci.cancel();
    }

    // Disco

    @Inject(method = "writeToNBTOptional", at = @At("HEAD"), cancellable = true)
    private void create$leaveToVehicle(NBTTagCompound tag, CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        boolean goesWithPlayer = riddenByEntity instanceof PortEntity && Riding.hasExactlyOnePlayer(self);
        if (goesWithPlayer || Riding.isSavedByVehicle(self)) cir.setReturnValue(false);
    }

    /** O 1.7.10 não grava quem tem passageiro, porque o passageiro é que grava o veículo. */
    @ModifyExpressionValue(
        method = "writeToNBTOptional",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/Entity;riddenByEntity:Lnet/minecraft/entity/Entity;",
            opcode = Opcodes.GETFIELD))
    private Entity create$saveWithRider(Entity rider) {
        return rider instanceof PortEntity ? null : rider;
    }

    @WrapOperation(
        method = "writeToNBT",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;writeMountToNBT(Lnet/minecraft/nbt/NBTTagCompound;)Z"))
    private boolean create$dontSaveVehicle(Entity vehicle, NBTTagCompound tag, Operation<Boolean> original) {
        return !Riding.isSavedByVehicle((Entity) (Object) this) && original.call(vehicle, tag);
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void create$saveRiders(NBTTagCompound tag, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (riddenByEntity instanceof PortEntity || self.port$savedPassengers() != null) Riding.savePassengers(self, tag);
    }
}
