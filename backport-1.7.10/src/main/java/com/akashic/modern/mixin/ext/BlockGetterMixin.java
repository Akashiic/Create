package com.akashic.modern.mixin.ext;

import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.BlockGetterExt;

/** Acrescenta {@link BlockGetterExt} à classe do jogo. */
@Mixin(IBlockAccess.class)
public interface BlockGetterMixin extends BlockGetterExt {}
