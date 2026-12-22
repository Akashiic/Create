package com.akashic.modern.mixin.ext;

import java.util.Collection;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.ext.LivingEntityExt;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/**
 * Acrescenta {@link LivingEntityExt} à classe do jogo. A prioridade é maior que a padrão porque o Hodgepodge troca
 * {@code updatePotionEffects} inteiro, e só um mixin aplicado depois dele pode injetar na versão nova.
 */
@Mixin(value = EntityLivingBase.class, priority = 1100)
public abstract class LivingEntityMixin implements LivingEntityExt {

    @Shadow
    protected EntityPlayer attackingPlayer;

    @Shadow
    protected int recentlyHit;

    @Shadow
    protected int entityAge;

    @Shadow
    protected boolean isJumping;

    @Override
    public boolean isJumping() {
        return isJumping;
    }

    @Override
    public void setLastHurtByPlayer(EntityPlayer player) {
        attackingPlayer = player;
        recentlyHit = ((EntityLivingBase) (Object) this).ticksExisted;
    }

    @Override
    public void setNoActionTime(int ticks) {
        entityAge = ticks;
    }

    /** Efeitos sem partículas não entram na cor delas; se nenhum solta, a cor 0 desliga o desenho. */
    @WrapOperation(
        method = "updatePotionEffects",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/potion/PotionHelper;calcPotionLiquidColor(Ljava/util/Collection;)I"))
    @SuppressWarnings("unchecked")
    private int create$onlyVisible(Collection<?> effects, Operation<Integer> original) {
        Collection<PotionEffect> visible = ((Collection<PotionEffect>) effects).stream()
            .filter(PotionEffect::isVisible)
            .toList();
        return visible.isEmpty() ? 0 : original.call(visible);
    }
}
