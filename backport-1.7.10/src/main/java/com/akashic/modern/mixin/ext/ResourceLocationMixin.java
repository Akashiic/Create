package com.akashic.modern.mixin.ext;

import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.ResourceLocationExt;

/** Acrescenta {@link ResourceLocationExt} à classe do jogo. */
@Mixin(ResourceLocation.class)
public abstract class ResourceLocationMixin implements ResourceLocationExt {}
