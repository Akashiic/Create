package com.akashic.modern.neoforge.internal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.entity.EntityMountEvent;
import com.akashic.modern.neoforge.event.entity.ProjectileImpactEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingBreatheEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingChangeTargetEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingChangeTargetEvent.LivingTargetType;
import com.akashic.modern.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingEvent.LivingVisibilityEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingExperienceDropEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingIncomingDamageEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingKnockBackEvent;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.entity.projectile.Projectile;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.HitResult;

/** Os eventos de criaturas que o Forge 1.7.10 não tem. Quem os dispara são os mixins, nos lugares em que o NeoForge os dispara. */
public final class EntityHooks {

    /** Distância em que qualquer um é notado, por mais escondido que esteja. */
    private static final double ALWAYS_SEEN = 2;
    private static final EquipmentSlot[] LEGACY_SLOTS = { EquipmentSlot.MAINHAND, EquipmentSlot.FEET,
        EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD };

    private EntityHooks() {}

    // Montar

    /**
     * @param vehicle o novo veículo, ou {@code null} para descer
     * @return {@code false} se alguém impediu
     */
    public static boolean mayRide(Entity rider, @Nullable Entity vehicle) {
        Entity current = rider.ridingEntity;
        if (vehicle == current) return true;
        if (vehicle != null) {
            // Montar em quem está montado nele o jogo já ignora, então não há o que perguntar.
            for (Entity e = vehicle.ridingEntity; e != null; e = e.ridingEntity) if (e == rider) return true;
            if (!allows(rider, vehicle, true)) return false;
        }
        return current == null || allows(rider, current, false);
    }

    private static boolean allows(Entity rider, Entity vehicle, boolean mounting) {
        var event = NeoForge.EVENT_BUS.post(new EntityMountEvent(rider, vehicle, rider.worldObj, mounting));
        if (!event.isCanceled()) return true;
        rider.setPositionAndRotation(
            rider.posX,
            rider.posY,
            rider.posZ,
            rider.prevRotationYaw,
            rider.prevRotationPitch);
        return false;
    }

    // Dano, empurrão e morte

    public static LivingIncomingDamageEvent incomingDamage(EntityLivingBase target, DamageSource source, float amount) {
        return NeoForge.EVENT_BUS.post(new LivingIncomingDamageEvent(target, source, amount));
    }

    public static LivingKnockBackEvent knockBack(EntityLivingBase target, float strength, double x, double z) {
        return NeoForge.EVENT_BUS.post(new LivingKnockBackEvent(target, strength, x, z));
    }

    /** @return quanta experiência a criatura larga ao morrer */
    public static int experience(EntityLivingBase dead, @Nullable EntityPlayer attacker, int amount) {
        var event = NeoForge.EVENT_BUS.post(new LivingExperienceDropEvent(dead, attacker, amount));
        return event.isCanceled() ? 0 : event.getDroppedExperience();
    }

    // Respiração

    /** @param refill quanto ar volta por tique, que no 1.7.10 é tudo o que falta */
    public static LivingBreatheEvent breathe(EntityLivingBase entity, boolean canBreathe, int consume, int refill) {
        return NeoForge.EVENT_BUS.post(new LivingBreatheEvent(entity, canBreathe, consume, refill));
    }

    // Equipamento

    /** @param slot numeração do 1.7.10: a mão e depois a armadura, dos pés para a cabeça */
    public static void equipmentChanged(EntityLivingBase entity, int slot, @Nullable ItemStack from,
        @Nullable ItemStack to) {
        NeoForge.EVENT_BUS.post(
            new LivingEquipmentChangeEvent(entity, LEGACY_SLOTS[slot], ItemStacks.wrap(from), ItemStacks.wrap(to)));
    }

    // Alvos

    /**
     * Pergunta se a criatura pode passar a perseguir este alvo.
     *
     * @return o evento, com o alvo que ficou valendo
     */
    public static LivingChangeTargetEvent changeTarget(EntityLivingBase mob, @Nullable EntityLivingBase target) {
        return NeoForge.EVENT_BUS.post(new LivingChangeTargetEvent(mob, target, LivingTargetType.MOB_TARGET));
    }

    /**
     * O mesmo para as criaturas de comportamento antigo, que também perseguem o que não é criatura.
     *
     * @return o alvo que vale, que é {@code current} se alguém impediu a troca
     */
    @Nullable
    public static Entity changeOldTarget(EntityLivingBase mob, @Nullable Entity current, @Nullable Entity target) {
        if (target != null && !(target instanceof EntityLivingBase)) return target;
        LivingChangeTargetEvent event = changeTarget(mob, (EntityLivingBase) target);
        return event.isCanceled() ? current : event.getNewAboutToBeSetTarget();
    }

    /**
     * Alcance em que a criatura nota o alvo. As regras do 1.7.10 para agachados e invisíveis continuam valendo; aqui
     * entra só o que os ouvintes mudaram.
     */
    public static double sightRange(EntityLivingBase target, @Nullable Entity looking, double range) {
        double before = target.isSneaking() ? 0.8 : 1;
        if (target.isInvisible() && target instanceof EntityPlayer player)
            before *= 0.7 * Math.max(0.1, player.getArmorVisibility());
        double after = Math
            .max(0, NeoForge.EVENT_BUS.post(new LivingVisibilityEvent(target, looking, before)).getVisibilityModifier());
        return after == before ? range : Math.max(range * after / before, ALWAYS_SEEN);
    }

    // Projéteis

    /** @return {@code false} se alguém impediu o projétil de acertar */
    public static boolean mayImpact(Entity projectile, MovingObjectPosition hit) {
        if (!(projectile instanceof Projectile shot)) return true;
        HitResult result = switch (hit.typeOfHit) {
            case BLOCK -> BlockHitResult.of(hit);
            case ENTITY -> EntityHitResult.of(hit);
            case MISS -> null;
        };
        return result == null || !NeoForge.EVENT_BUS.post(new ProjectileImpactEvent(shot, result)).isCanceled();
    }
}
