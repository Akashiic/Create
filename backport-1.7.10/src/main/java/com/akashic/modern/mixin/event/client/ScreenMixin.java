package com.akashic.modern.mixin.event.client;

import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.neoforge.internal.ClientInput;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Com uma tela aberta o Forge 1.7.10 não avisa do teclado nem do mouse. */
@Mixin(GuiScreen.class)
public abstract class ScreenMixin {

    @WrapOperation(
        method = "handleInput",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;handleMouseInput()V"))
    private void create$mouse(GuiScreen screen, Operation<Void> original) {
        if (!ClientInput.mouseReachesScreen()) return;
        original.call(screen);
        ClientInput.mouseAfter();
    }

    @WrapOperation(
        method = "handleInput",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;handleKeyboardInput()V"))
    private void create$keyboard(GuiScreen screen, Operation<Void> original) {
        original.call(screen);
        ClientInput.key();
    }
}
