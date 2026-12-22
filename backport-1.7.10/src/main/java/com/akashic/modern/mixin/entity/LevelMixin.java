package com.akashic.modern.mixin.entity;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.world.entity.PortEntity;
import com.akashic.modern.world.entity.Riding;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

/** Vários passageiros por entidade, colisão escolhida por cada uma e aviso de entrada e saída do mundo. */
@Mixin(value = World.class, priority = 1100)
public abstract class LevelMixin {

    @Shadow
    public boolean isRemote;

    /** O mundo solta quem não é o primeiro passageiro e o faz andar sozinho; aqui ele vê cada um como o primeiro. */
    @ModifyExpressionValue(
        method = "updateEntities",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/Entity;riddenByEntity:Lnet/minecraft/entity/Entity;",
            opcode = Opcodes.GETFIELD))
    private Entity create$everyRiderCounts(Entity first, @Local Entity rider) {
        return rider.ridingEntity instanceof PortEntity && rider.ridingEntity.hasPassenger(rider) ? rider : first;
    }

    /** O contador só anda quando a entidade vai mesmo ter o seu tick. */
    @Inject(
        method = "updateEntityWithOptionalForce",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/Entity;ticksExisted:I",
            opcode = Opcodes.PUTFIELD))
    private void create$beforeTick(Entity entity, boolean force, CallbackInfo ci) {
        Riding.restorePassengers(entity);
        Riding.dropMissing(entity);
    }

    @WrapOperation(
        method = "updateEntityWithOptionalForce",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;updateEntity(Lnet/minecraft/entity/Entity;)V"))
    private void create$tickEveryRider(World level, Entity first, Operation<Void> original,
        @Local(argsOnly = true) Entity vehicle) {
        if (!(vehicle instanceof PortEntity port)) {
            original.call(level, first);
            return;
        }
        for (Entity rider : port.port$passengers())
            if (!rider.isDead && rider.ridingEntity == vehicle) original.call(level, rider);
    }

    @WrapOperation(
        method = "getCollidingBoundingBoxes",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getBoundingBox()Lnet/minecraft/util/AxisAlignedBB;"))
    private AxisAlignedBB create$chooseCollision(Entity other, Operation<AxisAlignedBB> original,
        @Local(argsOnly = true) Entity mover) {
        if (other instanceof PortEntity && mover != null && !mover.canCollideWith(other)) return null;
        return original.call(other);
    }

    @ModifyVariable(method = "unloadEntities", at = @At("HEAD"), argsOnly = true)
    private List<Entity> create$unloadTogether(List<Entity> leaving) {
        return isRemote ? leaving : Riding.unloadedWith(leaving);
    }

    @Inject(method = "onEntityAdded", at = @At("TAIL"))
    private void create$joined(Entity entity, CallbackInfo ci) {
        if (entity instanceof PortEntity port) port.port$state()
            .joinedLevel();
    }

    @Inject(method = "onEntityRemoved", at = @At("TAIL"))
    private void create$left(Entity entity, CallbackInfo ci) {
        if (!(entity instanceof PortEntity port)) return;
        // No cliente, a entidade viva só espera o chunk voltar.
        if (!entity.isDead && isRemote) return;
        if (!entity.isDead) Riding.unloaded(port);
        port.port$state()
            .leftLevel();
    }

    /** Usado quando um jogador muda de dimensão ou renasce, e o 1.7.10 o deixa preso ao veículo do outro mundo. */
    @Inject(method = "removePlayerEntityDangerously", at = @At("HEAD"))
    private void create$leaveVehicle(Entity entity, CallbackInfo ci) {
        Riding.leaveVehicle(entity);
    }
}
