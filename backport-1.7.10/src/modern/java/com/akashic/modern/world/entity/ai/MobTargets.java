package com.akashic.modern.world.entity.ai;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntityPigZombie;

import cpw.mods.fml.relauncher.ReflectionHelper;

/** Como as criaturas do 1.7.10 escolhem e largam quem perseguem. */
public final class MobTargets {

    private static final Field RUNNING = ReflectionHelper
        .findField(EntityAITasks.class, "executingTaskEntries", "field_75780_b");
    private static final Field PIGMAN_ANGER = ReflectionHelper
        .findField(EntityPigZombie.class, "angerLevel", "field_70837_d");
    private static final Field PIGMAN_LAST_TARGET = ReflectionHelper
        .findField(EntityPigZombie.class, "field_110191_bu");

    private MobTargets() {}

    /** Reinicia as tarefas que estavam mantendo um alvo. */
    public static void stopSeeking(EntityLiving mob) {
        try {
            for (Object entry : (List<?>) RUNNING.get(mob.targetTasks))
                if (((EntityAITasks.EntityAITaskEntry) entry).action instanceof EntityAITarget task) task.resetTask();
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Acalma quem está com raiva de alguém que passa em {@code hidden}. O porco zumbi guarda a raiva sem dizer de quem,
     * então vale o último que ele perseguiu. O lobo e o enderman se acalmam sozinhos quando perdem o alvo.
     */
    public static void calmDown(EntityLiving mob, Predicate<Entity> hidden) {
        try {
            if (mob instanceof EntityPigZombie pigman) {
                Entity last = (Entity) PIGMAN_LAST_TARGET.get(pigman);
                if (last == null || !hidden.test(last)) return;
                PIGMAN_ANGER.setInt(pigman, 0);
                pigman.setTarget((Entity) null);
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
