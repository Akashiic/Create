package com.akashic.modern.mixin.ext;

import net.minecraft.client.gui.GuiIngame;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.ext.HudExt;

/** Acrescenta {@link HudExt} à classe do jogo. */
@Mixin(GuiIngame.class)
public abstract class HudMixin implements HudExt {

    @Shadow
    protected int remainingHighlightTicks;

    @Override
    public int modern$getToolHighlightTimer() {
        return remainingHighlightTicks;
    }
}
