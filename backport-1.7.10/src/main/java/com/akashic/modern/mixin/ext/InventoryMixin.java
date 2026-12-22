package com.akashic.modern.mixin.ext;

import net.minecraft.entity.player.InventoryPlayer;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.InventoryExt;

/** Acrescenta {@link InventoryExt} à classe do jogo. */
@Mixin(InventoryPlayer.class)
public abstract class InventoryMixin implements InventoryExt {}
