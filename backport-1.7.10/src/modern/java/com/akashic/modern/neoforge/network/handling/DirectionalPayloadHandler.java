package com.akashic.modern.neoforge.network.handling;

import com.akashic.modern.network.protocol.common.custom.CustomPacketPayload;

/** Um tratamento para cada lado, nos pacotes que vão e voltam. */
public record DirectionalPayloadHandler<T extends CustomPacketPayload> (IPayloadHandler<T> clientSide,
    IPayloadHandler<T> serverSide) implements IPayloadHandler<T> {

    @Override
    public void handle(T payload, IPayloadContext context) {
        if (context.flow()
            .isClientbound()) clientSide.handle(payload, context);
        else serverSide.handle(payload, context);
    }
}
