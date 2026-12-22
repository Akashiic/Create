package com.akashic.modern.network.protocol.common.custom;

import net.minecraft.util.ResourceLocation;

/** Conteúdo de um pacote de mod. */
public interface CustomPacketPayload {

    Type<? extends CustomPacketPayload> type();

    record Type<T extends CustomPacketPayload>(ResourceLocation id) {}
}
