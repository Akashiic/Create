package com.akashic.modern.mixin.ext;

import net.minecraft.entity.ai.attributes.IAttributeInstance;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.AttributeInstanceExt;

/** Acrescenta {@link AttributeInstanceExt} à classe do jogo. */
@Mixin(IAttributeInstance.class)
public interface AttributeInstanceMixin extends AttributeInstanceExt {}
