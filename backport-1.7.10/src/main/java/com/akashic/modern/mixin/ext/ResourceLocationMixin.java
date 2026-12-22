package com.akashic.modern.mixin.ext;

import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.ext.ResourceLocationExt;

/** Acrescenta {@link ResourceLocationExt} à classe do jogo. */
@Mixin(ResourceLocation.class)
public abstract class ResourceLocationMixin implements ResourceLocationExt {

    @Shadow
    @Final
    @Mutable
    private String resourceDomain;

    /**
     * O 1.7.10 troca por {@code minecraft} todo domínio de uma letra só, e as tags comuns entre mods moram em
     * {@code c:}. Só esse domínio é devolvido, para não mudar o que outros mods recebem.
     */
    @Inject(method = "<init>(Ljava/lang/String;)V", at = @At("RETURN"))
    private void modern$keepCommonDomain(String name, CallbackInfo ci) {
        if (name.startsWith("c:")) resourceDomain = "c";
    }
}
