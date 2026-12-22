package com.akashic.modern.mixin.ext;

import net.minecraft.nbt.NBTBase;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.TagExt;

/** Acrescenta {@link TagExt} à classe do jogo. */
@Mixin(NBTBase.class)
public abstract class TagMixin implements TagExt {}
