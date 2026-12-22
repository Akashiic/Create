package com.akashic.modern.mixin.ext;

import net.minecraft.item.Item;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.ItemExt;

/** Acrescenta {@link ItemExt} à classe do jogo. */
@Mixin(Item.class)
public abstract class ItemMixin implements ItemExt {}
