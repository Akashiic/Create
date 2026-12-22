package com.akashic.modern.neoforge.event.server;

import net.minecraft.server.MinecraftServer;

/** O servidor já aceita jogadores. */
public class ServerStartedEvent extends ServerLifecycleEvent {

    public ServerStartedEvent(MinecraftServer server) {
        super(server);
    }
}
