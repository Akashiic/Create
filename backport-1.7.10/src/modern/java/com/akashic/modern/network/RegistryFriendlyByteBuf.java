package com.akashic.modern.network;

import io.netty.buffer.ByteBuf;

/** Os registros do 1.7.10 são globais, então este buffer não carrega nada a mais. */
public class RegistryFriendlyByteBuf extends FriendlyByteBuf {

    public RegistryFriendlyByteBuf(ByteBuf buffer) {
        super(buffer);
    }
}
