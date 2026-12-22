package com.akashic.modern.mixin.ext;

import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.ext.PlayerExt;
import com.akashic.modern.world.entity.ai.attributes.Attributes;

/** Acrescenta {@link PlayerExt} à classe do jogo e o atributo do alcance a todo jogador. */
@Mixin(EntityPlayer.class)
public abstract class PlayerMixin implements PlayerExt {

    @Inject(method = "applyEntityAttributes", at = @At("RETURN"))
    private void create$registerRange(CallbackInfo ci) {
        ((EntityPlayer) (Object) this).getAttributeMap()
            .registerAttribute(Attributes.BLOCK_INTERACTION_RANGE.value());
    }
}
