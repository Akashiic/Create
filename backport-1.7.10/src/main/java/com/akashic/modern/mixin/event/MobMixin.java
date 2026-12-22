package com.akashic.modern.mixin.event;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.neoforge.event.entity.living.LivingChangeTargetEvent;
import com.akashic.modern.neoforge.internal.EntityHooks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

/** Evento de troca de alvo. O do Forge 1.7.10 chega depois da troca e não pode ser cancelado. */
@Mixin(EntityLiving.class)
public abstract class MobMixin {

    @WrapMethod(method = "setAttackTarget")
    private void create$changeTarget(EntityLivingBase target, Operation<Void> original) {
        LivingChangeTargetEvent event = EntityHooks.changeTarget((EntityLivingBase) (Object) this, target);
        if (!event.isCanceled()) original.call(event.getNewAboutToBeSetTarget());
    }
}
