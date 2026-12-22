package com.akashic.modern.mixin.event.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S01PacketJoinGame;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.neoforge.client.event.ClientPlayerNetworkEvent;
import com.akashic.modern.neoforge.common.NeoForge;

/** Avisa que o jogador entrou em um servidor. */
@Mixin(NetHandlerPlayClient.class)
public abstract class ClientConnectionMixin {

    @Shadow
    private Minecraft gameController;

    @Inject(method = "handleJoinGame", at = @At("RETURN"))
    private void create$join(S01PacketJoinGame packet, CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(
            new ClientPlayerNetworkEvent.LoggingIn(
                gameController.playerController,
                gameController.thePlayer,
                gameController.thePlayer.sendQueue.getNetworkManager()));
    }
}
