package com.akashic.modern.mixin.ext;

import net.minecraft.client.settings.GameSettings;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.OptionsExt;

/** Acrescenta {@link OptionsExt} à classe do jogo. */
@Mixin(GameSettings.class)
public abstract class OptionsMixin implements OptionsExt {}
