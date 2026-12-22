package com.akashic.modern.ext;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.EntityAITasks.EntityAITaskEntry;
import net.minecraft.entity.passive.EntityWolf;

/** Métodos modernos das criaturas que pensam. */
public interface MobExt {

    private EntityLiving mob() {
        return (EntityLiving) this;
    }

    /** Quem ela está atacando. As que ainda usam a inteligência antiga guardam isso em outro campo. */
    default EntityLivingBase getTarget() {
        EntityLivingBase target = mob().getAttackTarget();
        if (target != null) return target;
        return mob() instanceof EntityCreature c && c.getEntityToAttack() instanceof EntityLivingBase old ? old : null;
    }

    default void setTarget(EntityLivingBase target) {
        mob().setAttackTarget(target);
        if (mob() instanceof EntityCreature creature && (target == null || !port$usesTasks()))
            creature.setTarget((Entity) target);
    }

    /** Encerra as tarefas que escolhem alvo, para que nenhuma traga o anterior de volta. */
    default void stopTargetGoals() {
        for (Object entry : mob().targetTasks.taskEntries)
            if (((EntityAITaskEntry) entry).action instanceof EntityAITarget goal) goal.resetTask();
    }

    /** Faz as que só atacam quando provocadas esquecerem a provocação. */
    default void stopBeingAngry() {
        if (mob() instanceof EntityWolf wolf) wolf.setAngry(false);
    }

    /** Quem segura a guia. */
    default Entity getLeashHolder() {
        return mob().getLeashedToEntity();
    }

    default boolean isNoAi() {
        throw new AssertionError();
    }

    /** Sem inteligência ela não pensa, não anda e nem cai. */
    default void setNoAi(boolean value) {
        throw new AssertionError();
    }

    /** Se ela usa as tarefas novas, e não a inteligência antiga. */
    default boolean port$usesTasks() {
        throw new AssertionError();
    }
}
