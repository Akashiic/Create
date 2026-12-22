package com.akashic.modern.mixin.entity;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** O porco zumbi conta o tempo de raiva em um campo só dele. */
@Mixin(EntityPigZombie.class)
public abstract class PigZombieMixin extends EntityMob {

    @Shadow
    private int angerLevel;

    private PigZombieMixin(World level) {
        super(level);
    }

    @Override
    public void stopBeingAngry() {
        angerLevel = 0;
        entityToAttack = null;
    }
}
