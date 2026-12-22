package com.akashic.modern.mixin.ext;

import net.minecraft.entity.item.EntityItem;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.ItemEntityExt;

/** Acrescenta {@link ItemEntityExt} à classe do jogo. */
@Mixin(EntityItem.class)
public abstract class ItemEntityMixin implements ItemEntityExt {}
