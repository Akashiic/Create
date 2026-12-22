package com.akashic.modern.mixin.ext;

import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.KeyMappingExt;

/** Acrescenta {@link KeyMappingExt} à classe do jogo. */
@Mixin(KeyBinding.class)
public abstract class KeyMappingMixin implements KeyMappingExt {}
