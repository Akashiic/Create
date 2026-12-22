package com.akashic.modern.neoforge.event.tick;

import java.util.function.BooleanSupplier;

import net.minecraft.server.MinecraftServer;

import com.akashic.modern.neoforged.bus.api.Event;

/** Antes e depois de cada tique do servidor. */
public abstract class ServerTickEvent extends Event {

    private final BooleanSupplier haveTime;
    private final MinecraftServer server;

    protected ServerTickEvent(BooleanSupplier haveTime, MinecraftServer server) {
        this.haveTime = haveTime;
        this.server = server;
    }

    /** @return se o servidor ainda está dentro dos 50 ms deste tique */
    public boolean hasTime() {
        return haveTime.getAsBoolean();
    }

    public MinecraftServer getServer() {
        return server;
    }

    public static class Pre extends ServerTickEvent {

        public Pre(BooleanSupplier haveTime, MinecraftServer server) {
            super(haveTime, server);
        }
    }

    public static class Post extends ServerTickEvent {

        public Post(BooleanSupplier haveTime, MinecraftServer server) {
            super(haveTime, server);
        }
    }
}
