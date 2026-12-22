package com.akashic.modern.mixin.ext;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.ext.RenderExt;

/** Acrescenta {@link RenderExt} à classe do jogo. */
@Mixin(Render.class)
public abstract class RenderMixin implements RenderExt {

    @Shadow
    protected abstract ResourceLocation getEntityTexture(Entity entity);

    @Override
    public ResourceLocation modern$getTexture(Entity entity) {
        return getEntityTexture(entity);
    }
}
