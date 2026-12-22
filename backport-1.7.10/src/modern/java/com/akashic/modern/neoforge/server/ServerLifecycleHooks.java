package com.akashic.modern.neoforge.server;

import net.minecraft.server.MinecraftServer;

public final class ServerLifecycleHooks {

    private ServerLifecycleHooks() {}

    /** @return {@code null} se nenhum mundo está aberto neste computador */
    public static MinecraftServer getCurrentServer() {
        return MinecraftServer.getServer();
    }
}
