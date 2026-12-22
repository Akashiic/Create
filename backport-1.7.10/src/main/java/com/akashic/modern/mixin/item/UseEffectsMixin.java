package com.akashic.modern.mixin.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.neoforge.common.util.TriState;
import com.akashic.modern.world.item.ItemLogic;
import com.akashic.modern.world.item.UseEffects;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Migalhas e sons de quem usa um item do port, no ritmo do jogo moderno ou no que o item escolher. */
@Mixin(EntityPlayer.class)
public abstract class UseEffectsMixin {

    @Shadow
    private ItemStack itemInUse;

    @Shadow
    private int itemInUseCount;

    @Shadow
    protected abstract void updateItemUse(ItemStack stack, int count);

    @Inject(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/Item;onUsingTick(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;I)V",
            shift = At.Shift.AFTER,
            remap = false))
    private void create$tickEffects(CallbackInfo ci) {
        // O item pode ter parado o próprio uso neste tique.
        if (itemInUse == null || !(itemInUse.getItem() instanceof ItemLogic)) return;
        TriState choice = itemInUse.getItem() instanceof UseEffects item
            ? item.useEffectsNow(itemInUse, (EntityPlayer) (Object) this)
            : TriState.DEFAULT;
        boolean now = switch (choice) {
            case TRUE -> true;
            case FALSE -> false;
            case DEFAULT -> {
                int duration = itemInUse.getMaxItemUseDuration();
                yield duration - itemInUseCount > (int) (duration * 0.21875F) && itemInUseCount % 4 == 0;
            }
        };
        if (now) updateItemUse(itemInUse, 5);
    }

    /** O ritmo do 1.7.10 só serve para o que dura o tempo de comer. */
    @WrapOperation(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;updateItemUse(Lnet/minecraft/item/ItemStack;I)V"))
    private void create$legacyPace(EntityPlayer self, ItemStack stack, int count, Operation<Void> original) {
        if (!(stack.getItem() instanceof ItemLogic)) original.call(self, stack, count);
    }

    @Inject(method = "updateItemUse", at = @At("HEAD"), cancellable = true)
    private void create$ownEffects(ItemStack stack, int count, CallbackInfo ci) {
        EntityPlayer self = (EntityPlayer) (Object) this;
        if (stack.getItem() instanceof UseEffects item && item.triggerUseEffects(stack, self, count, self.getRNG()))
            ci.cancel();
    }
}
