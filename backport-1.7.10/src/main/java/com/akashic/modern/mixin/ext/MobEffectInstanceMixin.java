package com.akashic.modern.mixin.ext;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.ext.MobEffectInstanceExt;

/** Acrescenta {@link MobEffectInstanceExt} à classe do jogo e guarda se o efeito solta partículas e tem ícone. */
@Mixin(PotionEffect.class)
public abstract class MobEffectInstanceMixin implements MobEffectInstanceExt {

    @Unique
    private boolean create$visible = true;

    @Unique
    private boolean create$showIcon = true;

    @Override
    public boolean isVisible() {
        return create$visible;
    }

    @Override
    public boolean showIcon() {
        return create$showIcon;
    }

    @Override
    public void setVisibility(boolean visible, boolean showIcon) {
        create$visible = visible;
        create$showIcon = showIcon;
    }

    @Inject(method = "<init>(Lnet/minecraft/potion/PotionEffect;)V", at = @At("RETURN"))
    private void create$copyVisibility(PotionEffect other, CallbackInfo ci) {
        setVisibility(other.isVisible(), other.showIcon());
    }

    @Inject(method = "combine", at = @At("RETURN"))
    private void create$combineVisibility(PotionEffect other, CallbackInfo ci) {
        setVisibility(other.isVisible(), other.showIcon());
    }

    @Inject(method = "writeCustomPotionEffectToNBT", at = @At("RETURN"))
    private void create$saveVisibility(NBTTagCompound tag, CallbackInfoReturnable<NBTTagCompound> cir) {
        if (!create$visible) tag.setBoolean("ShowParticles", false);
        if (!create$showIcon) tag.setBoolean("ShowIcon", false);
    }

    @Inject(method = "readCustomPotionEffectFromNBT", at = @At("RETURN"))
    private static void create$loadVisibility(NBTTagCompound tag, CallbackInfoReturnable<PotionEffect> cir) {
        PotionEffect effect = cir.getReturnValue();
        if (effect == null) return;
        effect.setVisibility(
            !tag.hasKey("ShowParticles") || tag.getBoolean("ShowParticles"),
            !tag.hasKey("ShowIcon") || tag.getBoolean("ShowIcon"));
    }
}
