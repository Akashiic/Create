package com.akashic.modern.mixin.entity;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.entity.PortEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

/** O mesmo que {@link LevelMixin}, para o que o mundo do cliente faz por conta própria. */
@Mixin(WorldClient.class)
public abstract class ClientLevelMixin {

    @ModifyExpressionValue(
        method = "removeAllEntities",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/Entity;riddenByEntity:Lnet/minecraft/entity/Entity;",
            opcode = Opcodes.GETFIELD))
    private Entity create$everyRiderCounts(Entity first, @Local Entity rider) {
        return rider.ridingEntity instanceof PortEntity && rider.ridingEntity.hasPassenger(rider) ? rider : first;
    }

    @ModifyReturnValue(method = "removeEntityFromWorld", at = @At("RETURN"))
    private Entity create$removedByServer(Entity entity) {
        if (entity instanceof PortEntity port) port.onClientRemoval();
        return entity;
    }
}
