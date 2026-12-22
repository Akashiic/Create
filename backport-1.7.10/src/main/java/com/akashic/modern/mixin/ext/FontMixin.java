package com.akashic.modern.mixin.ext;

import net.minecraft.client.gui.FontRenderer;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.FontExt;

/** Acrescenta {@link FontExt} à classe do jogo. */
@Mixin(FontRenderer.class)
public abstract class FontMixin implements FontExt {}
