package com.akashic.modern.neoforge.client.event;

import com.akashic.modern.neoforged.bus.api.Event;

/** Antes e depois de cada tique do cliente, mesmo fora de um mundo. */
public abstract class ClientTickEvent extends Event {

    protected ClientTickEvent() {}

    public static class Pre extends ClientTickEvent {}

    public static class Post extends ClientTickEvent {}
}
