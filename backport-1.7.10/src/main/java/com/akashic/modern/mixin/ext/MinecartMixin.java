package com.akashic.modern.mixin.ext;

import net.minecraft.entity.item.EntityMinecart;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.MinecartExt;

/** Acrescenta {@link MinecartExt} à classe do jogo. */
@Mixin(EntityMinecart.class)
public abstract class MinecartMixin implements MinecartExt {}
