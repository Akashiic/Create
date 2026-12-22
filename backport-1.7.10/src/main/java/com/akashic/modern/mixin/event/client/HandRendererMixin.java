package com.akashic.modern.mixin.event.client;

import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.neoforge.internal.ClientHands;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;

/**
 * Oferece a mão em primeira pessoa aos ouvintes. Se um a desenha, o jogo segue até o fim como se ela não existisse,
 * porque é no fim que o Backhand desenha a outra.
 */
@Mixin(ItemRenderer.class)
public abstract class HandRendererMixin {

    @Shadow
    private float equippedProgress;
    @Shadow
    private float prevEquippedProgress;

    @ModifyExpressionValue(
        method = "renderItemInFirstPerson",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/ItemRenderer;itemToRender:Lnet/minecraft/item/ItemStack;",
            opcode = Opcodes.GETFIELD))
    private ItemStack create$offerHand(ItemStack shown, @Local(argsOnly = true) float partialTicks,
        @Share("drawn") LocalBooleanRef drawn) {
        drawn.set(
            ClientHands.drawn(
                (ItemRenderer) (Object) this,
                shown,
                partialTicks,
                prevEquippedProgress + (equippedProgress - prevEquippedProgress) * partialTicks));
        return drawn.get() ? null : shown;
    }

    @ModifyExpressionValue(
        method = "renderItemInFirstPerson",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;isInvisible()Z"))
    private boolean create$hideArm(boolean original, @Share("drawn") LocalBooleanRef drawn) {
        return original || drawn.get();
    }
}
