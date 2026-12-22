package com.akashic.modern.neoforge.event.server;

import net.minecraft.server.MinecraftServer;

/** Antes de o servidor carregar os mundos. A configuração do servidor já foi lida. */
public class ServerAboutToStartEvent extends ServerLifecycleEvent {

    public ServerAboutToStartEvent(MinecraftServer server) {
        super(server);
    }
}
