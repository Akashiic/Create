package com.akashic.modern.mixin.ext;

import net.minecraft.network.NetHandlerPlayServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.ext.ServerConnectionExt;

/** Acrescenta {@link ServerConnectionExt} à classe do jogo. */
@Mixin(NetHandlerPlayServer.class)
public abstract class ServerConnectionMixin implements ServerConnectionExt {

    @Shadow
    private int floatingTickCount;

    @Override
    public void resetAboveGroundTicks() {
        floatingTickCount = 0;
    }
}
