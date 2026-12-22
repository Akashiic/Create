package com.akashic.modern.mixin.ext;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.BlockEntityExt;

/** Acrescenta {@link BlockEntityExt} à classe do jogo. */
@Mixin(TileEntity.class)
public abstract class BlockEntityMixin implements BlockEntityExt {}
