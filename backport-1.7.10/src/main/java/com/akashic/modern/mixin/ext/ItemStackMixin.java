package com.akashic.modern.mixin.ext;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.ItemStackExt;

/** Acrescenta {@link ItemStackExt} à classe do jogo. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements ItemStackExt {}
