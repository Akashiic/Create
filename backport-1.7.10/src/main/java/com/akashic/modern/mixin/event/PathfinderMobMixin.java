package com.akashic.modern.mixin.event;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.neoforge.internal.EntityHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

/** Evento de troca de alvo das criaturas de comportamento antigo, como a aranha e o enderman. */
@Mixin(EntityCreature.class)
public abstract class PathfinderMobMixin {

    @Shadow
    protected Entity entityToAttack;

    @ModifyExpressionValue(
        method = "updateEntityActionState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityCreature;findPlayerToAttack()Lnet/minecraft/entity/Entity;"))
    private Entity create$findTarget(Entity found) {
        return found == null ? null : EntityHooks.changeOldTarget((EntityLivingBase) (Object) this, null, found);
    }

    @WrapMethod(method = "setTarget")
    private void create$changeTarget(Entity target, Operation<Void> original) {
        original.call(EntityHooks.changeOldTarget((EntityLivingBase) (Object) this, entityToAttack, target));
    }
}
