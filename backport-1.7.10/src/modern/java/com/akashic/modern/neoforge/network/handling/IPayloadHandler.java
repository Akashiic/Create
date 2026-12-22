package com.akashic.modern.neoforge.network.handling;

import com.akashic.modern.network.protocol.common.custom.CustomPacketPayload;

/** O que fazer quando um pacote chega. Roda na linha de execução principal do lado que o recebeu. */
@FunctionalInterface
public interface IPayloadHandler<T extends CustomPacketPayload> {

    void handle(T payload, IPayloadContext context);
}
