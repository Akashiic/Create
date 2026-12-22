package com.akashic.modern.mixin.ext;

import net.minecraft.block.Block;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.BlockExt;

/** Acrescenta {@link BlockExt} à classe do jogo. */
@Mixin(Block.class)
public abstract class BlockMixin implements BlockExt {}
