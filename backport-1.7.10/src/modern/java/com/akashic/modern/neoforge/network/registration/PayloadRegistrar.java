package com.akashic.modern.neoforge.network.registration;

import com.akashic.modern.neoforge.internal.PayloadChannel;
import com.akashic.modern.neoforge.network.handling.IPayloadHandler;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.network.protocol.PacketFlow;
import com.akashic.modern.network.protocol.common.custom.CustomPacketPayload;

/**
 * Registra os pacotes de um mod. A versão não é negociada: o FML do 1.7.10 já recusa a conexão quando o mod não é o mesmo
 * dos dois lados.
 */
public final class PayloadRegistrar {

    private final String version;

    public PayloadRegistrar(String version) {
        if (version.isBlank()) throw new IllegalArgumentException("A versão dos pacotes não pode ser vazia");
        this.version = version;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type,
        StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        PayloadChannel.register(type, codec, handler, PacketFlow.CLIENTBOUND);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type,
        StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        PayloadChannel.register(type, codec, handler, PacketFlow.SERVERBOUND);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(CustomPacketPayload.Type<T> type,
        StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        PayloadChannel.register(type, codec, handler, PacketFlow.CLIENTBOUND, PacketFlow.SERVERBOUND);
        return this;
    }

    public PayloadRegistrar executesOn(HandlerThread thread) {
        return this;
    }

    public PayloadRegistrar versioned(String version) {
        return new PayloadRegistrar(version);
    }

    public PayloadRegistrar optional() {
        return this;
    }

    public String version() {
        return version;
    }
}
