package com.akashic.modern.neoforge.event.server;

import net.minecraft.server.MinecraftServer;

import com.akashic.modern.neoforged.bus.api.Event;

/** Etapa da vida de um servidor, dedicado ou do jogo de um jogador. */
public abstract class ServerLifecycleEvent extends Event {

    protected final MinecraftServer server;

    public ServerLifecycleEvent(MinecraftServer server) {
        this.server = server;
    }

    public MinecraftServer getServer() {
        return server;
    }
}
