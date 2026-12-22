package com.akashic.modern.neoforge.event.server;

import net.minecraft.server.MinecraftServer;

/** O servidor parou e salvou tudo. */
public class ServerStoppedEvent extends ServerLifecycleEvent {

    public ServerStoppedEvent(MinecraftServer server) {
        super(server);
    }
}
