package com.akashic.modern.mixin.ext;

import net.minecraft.entity.passive.EntityHorse;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.HorseExt;

/** Acrescenta {@link HorseExt} à classe do jogo. */
@Mixin(EntityHorse.class)
public abstract class HorseMixin implements HorseExt {}
