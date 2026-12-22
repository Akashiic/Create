package com.akashic.modern.mixin.event.client;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.neoforge.client.ClientHooks;
import com.akashic.modern.neoforge.internal.ClientDrawing;
import com.akashic.modern.world.entity.HumanoidArm;

/** Guarda onde o jogador vai ser desenhado e oferece o braço dele em primeira pessoa aos ouvintes. */
@Mixin(RenderPlayer.class)
public abstract class PlayerRendererMixin {

    @Inject(method = "doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V", at = @At("HEAD"))
    private void create$place(AbstractClientPlayer player, double x, double y, double z, float yaw,
        float partialTicks, CallbackInfo ci) {
        ClientDrawing.playerAt(x, y, z);
    }

    @Inject(method = "renderFirstPersonArm", at = @At("HEAD"), cancellable = true)
    private void create$offerArm(EntityPlayer player, CallbackInfo ci) {
        if (player instanceof AbstractClientPlayer client
            && ClientHooks.renderSpecificFirstPersonArm(client, HumanoidArm.RIGHT)) ci.cancel();
    }
}
