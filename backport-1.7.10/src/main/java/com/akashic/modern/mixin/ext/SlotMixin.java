package com.akashic.modern.mixin.ext;

import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.SlotExt;

/** Acrescenta {@link SlotExt} à classe do jogo. */
@Mixin(Slot.class)
public abstract class SlotMixin implements SlotExt {}
