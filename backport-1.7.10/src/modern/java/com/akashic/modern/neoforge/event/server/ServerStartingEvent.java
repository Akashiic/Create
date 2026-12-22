package com.akashic.modern.neoforge.event.server;

import net.minecraft.server.MinecraftServer;

/** Os mundos já existem, mas ninguém pode entrar ainda. */
public class ServerStartingEvent extends ServerLifecycleEvent {

    public ServerStartingEvent(MinecraftServer server) {
        super(server);
    }
}
