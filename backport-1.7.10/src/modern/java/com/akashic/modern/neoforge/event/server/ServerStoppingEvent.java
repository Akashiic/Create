package com.akashic.modern.neoforge.event.server;

import net.minecraft.server.MinecraftServer;

/** O servidor vai parar; os mundos e os jogadores ainda estão nele. */
public class ServerStoppingEvent extends ServerLifecycleEvent {

    public ServerStoppingEvent(MinecraftServer server) {
        super(server);
    }
}
