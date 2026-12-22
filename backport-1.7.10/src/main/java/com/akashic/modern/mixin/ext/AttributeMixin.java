package com.akashic.modern.mixin.ext;

import net.minecraft.entity.ai.attributes.IAttribute;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.AttributeExt;

/** Acrescenta {@link AttributeExt} à classe do jogo. */
@Mixin(IAttribute.class)
public interface AttributeMixin extends AttributeExt {}
