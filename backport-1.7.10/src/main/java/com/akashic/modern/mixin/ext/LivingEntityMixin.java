package com.akashic.modern.mixin.ext;

import java.util.Collection;
import java.util.Random;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.ext.LivingEntityExt;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.effect.MobEffects;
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
    public boolean port$isJumping() {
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

    /** O cliente não recebe os efeitos dos outros, só esta marca. */
    @Inject(method = "updatePotionEffects", at = @At("RETURN"))
    private void create$markGlowing(CallbackInfo ci) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (!self.worldObj.isRemote) self.setGlowing(self.hasEffect(MobEffects.GLOWING));
    }

    /** O rastro roxo entre o lugar de antes e o de agora, que o 1.7.10 não desenha para quem não é enderman. */
    @Inject(method = "handleHealthUpdate", at = @At("HEAD"), cancellable = true)
    private void create$teleportTrail(byte event, CallbackInfo ci) {
        if (event != TELEPORT_EVENT) return;
        ci.cancel();
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        Random random = self.getRandom();
        for (int i = 0; i < 128; i++) {
            double way = i / 127D;
            self.worldObj.spawnParticle(
                "portal",
                Mth.lerp(way, self.prevPosX, self.posX) + (random.nextDouble() - 0.5) * self.width * 2,
                Mth.lerp(way, self.getPreviousY(), self.getY()) + random.nextDouble() * self.height,
                Mth.lerp(way, self.prevPosZ, self.posZ) + (random.nextDouble() - 0.5) * self.width * 2,
                (random.nextFloat() - 0.5F) * 0.2F,
                (random.nextFloat() - 0.5F) * 0.2F,
                (random.nextFloat() - 0.5F) * 0.2F);
        }
    }
}
