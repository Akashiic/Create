package com.akashic.modern.mixin.ext;

import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.TexturedQuad;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.ext.ModelBoxExt;

/** Acrescenta {@link ModelBoxExt} à classe do jogo. */
@Mixin(ModelBox.class)
public abstract class ModelBoxMixin implements ModelBoxExt {

    @Shadow
    private TexturedQuad[] quadList;

    @Override
    public TexturedQuad[] modern$quads() {
        return quadList;
    }
}
