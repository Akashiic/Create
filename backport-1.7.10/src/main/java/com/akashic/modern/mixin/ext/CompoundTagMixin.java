package com.akashic.modern.mixin.ext;

import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.CompoundTagExt;

/** Acrescenta {@link CompoundTagExt} à classe do jogo. */
@Mixin(NBTTagCompound.class)
public abstract class CompoundTagMixin implements CompoundTagExt {}
