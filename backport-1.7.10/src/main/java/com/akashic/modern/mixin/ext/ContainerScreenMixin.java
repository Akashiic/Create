package com.akashic.modern.mixin.ext;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.ext.ContainerScreenExt;

/** Acrescenta {@link ContainerScreenExt} à classe do jogo e esconde os espaços desligados. */
@Mixin(GuiContainer.class)
public abstract class ContainerScreenMixin implements ContainerScreenExt {

    @Shadow
    private Slot theSlot;

    @Override
    public Slot modern$getHoveredSlot() {
        return theSlot;
    }

    private static boolean modern$isInactive(Slot slot) {
        return slot instanceof com.akashic.modern.world.inventory.Slot modern && !modern.isActive();
    }

    @Inject(method = "func_146977_a", at = @At("HEAD"), cancellable = true)
    private void modern$skipInactiveSlot(Slot slot, CallbackInfo ci) {
        if (modern$isInactive(slot)) ci.cancel();
    }

    @Inject(method = "isMouseOverSlot", at = @At("HEAD"), cancellable = true)
    private void modern$ignoreInactiveSlot(Slot slot, int mouseX, int mouseY, CallbackInfoReturnable<Boolean> cir) {
        if (modern$isInactive(slot)) cir.setReturnValue(false);
    }
}
