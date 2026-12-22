package com.akashic.modern.mixin.ext;

import net.minecraft.client.renderer.texture.TextureManager;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.TextureManagerExt;

/** Acrescenta {@link TextureManagerExt} à classe do jogo. */
@Mixin(TextureManager.class)
public abstract class TextureManagerMixin implements TextureManagerExt {}
