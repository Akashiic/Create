package com.akashic.modern.mixin.ext;

import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.PlayerExt;

/** Acrescenta {@link PlayerExt} à classe do jogo. */
@Mixin(EntityPlayer.class)
public abstract class PlayerMixin implements PlayerExt {}
