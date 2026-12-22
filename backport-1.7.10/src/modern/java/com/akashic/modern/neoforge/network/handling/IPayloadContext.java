package com.akashic.modern.neoforge.network.handling;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import net.minecraft.entity.player.EntityPlayer;

import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.protocol.PacketFlow;
import com.akashic.modern.network.protocol.common.custom.CustomPacketPayload;

/** De onde veio um pacote e o que se pode fazer com quem o mandou. */
public interface IPayloadContext {

    /** No servidor, quem mandou o pacote; no cliente, o jogador desta instalação. */
    EntityPlayer player();

    PacketFlow flow();

    void reply(CustomPacketPayload payload);

    void disconnect(Component reason);

    /**
     * O 1.7.10 já entrega os pacotes na linha principal, e nela o NeoForge também faz a tarefa na hora. Um erro é
     * anotado no registro e não derruba a conexão.
     */
    CompletableFuture<Void> enqueueWork(Runnable task);

    <T> CompletableFuture<T> enqueueWork(Supplier<T> task);
}
