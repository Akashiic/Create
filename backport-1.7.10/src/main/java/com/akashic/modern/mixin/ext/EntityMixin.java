package com.akashic.modern.mixin.ext;

import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.EntityExt;

/** Acrescenta {@link EntityExt} à classe do jogo. */
@Mixin(Entity.class)
public abstract class EntityMixin implements EntityExt {}
