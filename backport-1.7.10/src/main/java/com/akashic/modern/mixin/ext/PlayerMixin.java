package com.akashic.modern.mixin.ext;

import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.ext.PlayerExt;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.world.entity.PlayerRange;
import com.akashic.modern.world.entity.ai.attributes.Attributes;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

/** Acrescenta {@link PlayerExt} à classe do jogo e o atributo do alcance a todo jogador. */
@Mixin(EntityPlayer.class)
public abstract class PlayerMixin implements PlayerExt {

    @Inject(method = "applyEntityAttributes", at = @At("RETURN"))
    private void create$registerRange(CallbackInfo ci) {
        ((EntityPlayer) (Object) this).getAttributeMap()
            .registerAttribute(Attributes.BLOCK_INTERACTION_RANGE.value());
    }

    /** No criativo a mão alcança meio bloco a mais. */
    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void create$creativeRange(CallbackInfo ci) {
        EntityPlayer self = (EntityPlayer) (Object) this;
        if (self.worldObj.isRemote) return;
        IAttributeInstance range = self.getEntityAttribute(Attributes.BLOCK_INTERACTION_RANGE.value());
        boolean has = range.hasModifier(PlayerRange.CREATIVE.id());
        if (has == self.capabilities.isCreativeMode) return;
        if (has) range.removeModifier(PlayerRange.CREATIVE.id());
        else range.addTransientModifier(PlayerRange.CREATIVE);
    }

    @ModifyExpressionValue(
        method = "updateItemUse",
        at = @At(value = "CONSTANT", args = "stringValue=random.eat"))
    private String create$eatingSound(String sound, @Local(argsOnly = true) ItemStack stack) {
        SoundEvent own = stack.getEatingSound();
        return own == SoundEvents.GENERIC_EAT ? sound : own.id();
    }

    @ModifyExpressionValue(
        method = "updateItemUse",
        at = @At(value = "CONSTANT", args = "stringValue=random.drink"))
    private String create$drinkingSound(String sound, @Local(argsOnly = true) ItemStack stack) {
        SoundEvent own = stack.getDrinkingSound();
        return own == SoundEvents.GENERIC_DRINK ? sound : own.id();
    }
}
