package com.akashic.modern.mixin.event;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.neoforge.internal.EntityHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** O monstro que revida troca de alvo sem passar por nenhum método. */
@Mixin(EntityMob.class)
public abstract class MonsterMixin extends EntityCreature {

    private MonsterMixin(World world) {
        super(world);
    }

    @WrapOperation(
        method = "attackEntityFrom",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/monster/EntityMob;entityToAttack:Lnet/minecraft/entity/Entity;",
            opcode = Opcodes.PUTFIELD))
    private void create$retaliate(EntityMob self, Entity attacker, Operation<Void> original) {
        original.call(self, EntityHooks.changeOldTarget(self, entityToAttack, attacker));
    }
}
