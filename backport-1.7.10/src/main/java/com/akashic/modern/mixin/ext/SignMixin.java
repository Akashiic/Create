package com.akashic.modern.mixin.ext;

import net.minecraft.tileentity.TileEntitySign;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.SignExt;

/** Acrescenta {@link SignExt} à classe do jogo. */
@Mixin(TileEntitySign.class)
public abstract class SignMixin implements SignExt {}
