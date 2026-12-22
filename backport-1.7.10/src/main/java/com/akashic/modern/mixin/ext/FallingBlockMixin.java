package com.akashic.modern.mixin.ext;

import net.minecraft.entity.item.EntityFallingBlock;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.FallingBlockExt;

/** Acrescenta {@link FallingBlockExt} à classe do jogo. */
@Mixin(EntityFallingBlock.class)
public abstract class FallingBlockMixin implements FallingBlockExt {}
