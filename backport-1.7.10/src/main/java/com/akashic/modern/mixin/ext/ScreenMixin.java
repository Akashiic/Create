package com.akashic.modern.mixin.ext;

import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.ScreenExt;

/** Acrescenta {@link ScreenExt} à classe do jogo. */
@Mixin(GuiScreen.class)
public abstract class ScreenMixin implements ScreenExt {}
