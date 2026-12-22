package com.akashic.modern.mixin.ext;

import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.DamageSourceExt;

/** Acrescenta {@link DamageSourceExt} à classe do jogo. */
@Mixin(DamageSource.class)
public abstract class DamageSourceMixin implements DamageSourceExt {}
