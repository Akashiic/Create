package com.akashic.modern.network.protocol;

/** Para que lado um pacote vai. */
public enum PacketFlow {

    SERVERBOUND("serverbound"),
    CLIENTBOUND("clientbound");

    private final String id;

    PacketFlow(String id) {
        this.id = id;
    }

    public PacketFlow getOpposite() {
        return this == CLIENTBOUND ? SERVERBOUND : CLIENTBOUND;
    }

    public boolean isClientbound() {
        return this == CLIENTBOUND;
    }

    public boolean isServerbound() {
        return this == SERVERBOUND;
    }

    public String id() {
        return id;
    }
}
