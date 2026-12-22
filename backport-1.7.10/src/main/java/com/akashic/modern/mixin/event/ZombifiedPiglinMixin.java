package com.akashic.modern.mixin.event;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.neoforge.internal.EntityHooks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

/** O porco-zumbi impedido de perseguir alguém também não fica com raiva. */
@Mixin(EntityPigZombie.class)
public abstract class ZombifiedPiglinMixin extends EntityCreature {

    private ZombifiedPiglinMixin(World world) {
        super(world);
    }

    @WrapMethod(method = "becomeAngryAt")
    private void create$becomeAngry(Entity target, Operation<Void> original) {
        Entity allowed = EntityHooks.changeOldTarget(this, entityToAttack, target);
        if (allowed == target) original.call(target);
        else entityToAttack = allowed;
    }
}
