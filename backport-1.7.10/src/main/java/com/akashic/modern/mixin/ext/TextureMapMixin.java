package com.akashic.modern.mixin.ext;

import net.minecraft.client.renderer.texture.TextureMap;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.TextureMapExt;

/** Acrescenta {@link TextureMapExt} à classe do jogo. */
@Mixin(TextureMap.class)
public abstract class TextureMapMixin implements TextureMapExt {}
