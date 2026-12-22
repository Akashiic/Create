package com.akashic.modern.neoforge.internal;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.Packet;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.neoforge.network.PacketDistributor;
import com.akashic.modern.neoforge.network.handling.IPayloadContext;
import com.akashic.modern.neoforge.network.handling.IPayloadHandler;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.network.protocol.PacketFlow;
import com.akashic.modern.network.protocol.common.custom.CustomPacketPayload;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLEventChannel;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/**
 * O canal do FML por onde passam todos os pacotes registrados pelo port. Cada um leva o próprio nome, como no jogo
 * moderno. O que não cabe em um pacote do 1.7.10 vai em pedaços, que chegam na ordem e são juntados do outro lado.
 */
public final class PayloadChannel {

    private static final Logger LOGGER = LogManager.getLogger("Create/Rede");

    private static final String NAME = "create|payload";
    private static final int WHOLE = 0;
    private static final int PART = 1;
    private static final int LAST_PART = 2;
    /** Os do 1.7.10 são 32766 para o servidor e 2097050 para o cliente, e um byte de cada diz o que o pacote é. */
    private static final Map<PacketFlow, Integer> LARGEST_PART = new EnumMap<>(
        Map.of(PacketFlow.SERVERBOUND, 32000, PacketFlow.CLIENTBOUND, 1000000));
    /** O maior pacote do jogo moderno. Sem um limite, um cliente poderia encher a memória do servidor. */
    private static final int LARGEST_FROM_CLIENT = 8 << 20;

    private record Kind<T extends CustomPacketPayload> (StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
        IPayloadHandler<T> handler) {

        void receive(RegistryFriendlyByteBuf buffer, ResourceLocation id, IPayloadContext context) {
            T payload = codec.decode(buffer);
            if (buffer.isReadable()) throw new IllegalStateException(
                "O pacote " + id + " trouxe " + buffer.readableBytes() + " bytes a mais do que o esperado");
            try {
                handler.handle(payload, context);
            } catch (Exception e) {
                // Como no NeoForge, um erro no tratamento não derruba a conexão; um erro na leitura derruba.
                LOGGER.error("Erro ao tratar o pacote {}", id, e);
            }
        }
    }

    private static final Map<PacketFlow, Map<ResourceLocation, Kind<?>>> KINDS = new EnumMap<>(
        Map.of(PacketFlow.SERVERBOUND, new HashMap<>(), PacketFlow.CLIENTBOUND, new HashMap<>()));

    /** O que já chegou de um pacote grande, por conexão. */
    private static final Map<INetHandler, ByteBuf> PENDING_ON_SERVER = new WeakHashMap<>();
    private static final Map<INetHandler, ByteBuf> PENDING_ON_CLIENT = new WeakHashMap<>();

    private static FMLEventChannel channel;

    private PayloadChannel() {}

    /** Antes de qualquer conexão, dos dois lados. */
    static void open() {
        channel = NetworkRegistry.INSTANCE.newEventDrivenChannel(NAME);
        channel.register(new Listener());
    }

    public static <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type,
        StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler, PacketFlow... flows) {
        for (PacketFlow flow : flows) if (KINDS.get(flow)
            .putIfAbsent(type.id(), new Kind<>(codec, handler)) != null)
            throw new IllegalStateException("O pacote " + type.id() + " foi registrado duas vezes");
    }

    // Envio

    public static List<Packet> encode(PacketFlow flow, CustomPacketPayload payload, CustomPacketPayload... more) {
        List<Packet> packets = new ArrayList<>();
        encode(flow, payload, packets);
        for (CustomPacketPayload next : more) encode(flow, next, packets);
        return packets;
    }

    private static <T extends CustomPacketPayload> void encode(PacketFlow flow, T payload, List<Packet> packets) {
        ResourceLocation id = payload.type()
            .id();
        @SuppressWarnings("unchecked")
        Kind<T> kind = (Kind<T>) KINDS.get(flow)
            .get(id);
        if (kind == null)
            throw new UnsupportedOperationException("O pacote " + id + " não foi registrado como " + flow.id());
        ByteBuf bytes = Unpooled.buffer();
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(bytes);
        buffer.writeResourceLocation(id);
        kind.codec()
            .encode(buffer, payload);

        int largest = LARGEST_PART.get(flow);
        if (bytes.readableBytes() <= largest) {
            packets.add(packet(WHOLE, bytes));
            return;
        }
        while (bytes.readableBytes() > largest) packets.add(packet(PART, bytes.readSlice(largest)));
        packets.add(packet(LAST_PART, bytes));
    }

    private static Packet packet(int part, ByteBuf content) {
        // O FML manda o vetor inteiro, por isso ele precisa ter o tamanho exato.
        byte[] exact = new byte[content.readableBytes() + 1];
        exact[0] = (byte) part;
        content.readBytes(exact, 1, exact.length - 1);
        return new FMLProxyPacket(Unpooled.wrappedBuffer(exact), NAME);
    }

    public static void sendToServer(Packet packet) {
        channel.sendToServer((FMLProxyPacket) packet);
    }

    // Chegada

    public static final class Listener {

        @SubscribeEvent
        public void onServer(FMLNetworkEvent.ServerCustomPacketEvent event) {
            NetHandlerPlayServer connection = (NetHandlerPlayServer) event.handler;
            receive(
                event.packet,
                PENDING_ON_SERVER,
                connection,
                LARGEST_FROM_CLIENT,
                new ServerContext(connection.playerEntity));
        }

        @SubscribeEvent
        public void onClient(FMLNetworkEvent.ClientCustomPacketEvent event) {
            receive(event.packet, PENDING_ON_CLIENT, event.handler, Integer.MAX_VALUE, new ClientContext(event));
        }
    }

    private static void receive(FMLProxyPacket packet, Map<INetHandler, ByteBuf> pending, INetHandler connection,
        int limit, IPayloadContext context) {
        ByteBuf bytes = packet.payload();
        int part = bytes.readUnsignedByte();
        if (part != WHOLE) {
            ByteBuf joined = pending.computeIfAbsent(connection, c -> Unpooled.buffer());
            if (joined.readableBytes() + bytes.readableBytes() > limit) {
                pending.remove(connection);
                throw new IllegalStateException("Pacote grande demais");
            }
            joined.writeBytes(bytes);
            if (part != LAST_PART) return;
            pending.remove(connection);
            bytes = joined;
        }
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(bytes);
        ResourceLocation id = buffer.readResourceLocation();
        Kind<?> kind = KINDS.get(context.flow())
            .get(id);
        if (kind == null) throw new IllegalStateException("Pacote desconhecido: " + id);
        kind.receive(buffer, id, context);
    }

    private abstract static class Context implements IPayloadContext {

        @Override
        public CompletableFuture<Void> enqueueWork(Runnable task) {
            return enqueueWork(() -> {
                task.run();
                return null;
            });
        }

        @Override
        public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
            try {
                return CompletableFuture.completedFuture(task.get());
            } catch (Exception e) {
                LOGGER.error("Erro ao tratar um pacote", e);
                return CompletableFuture.failedFuture(e);
            }
        }
    }

    private static final class ServerContext extends Context {

        private final EntityPlayerMP player;

        ServerContext(EntityPlayerMP player) {
            this.player = player;
        }

        @Override
        public EntityPlayer player() {
            return player;
        }

        @Override
        public PacketFlow flow() {
            return PacketFlow.SERVERBOUND;
        }

        @Override
        public void reply(CustomPacketPayload payload) {
            PacketDistributor.sendToPlayer(player, payload);
        }

        @Override
        public void disconnect(Component reason) {
            player.playerNetServerHandler.kickPlayerFromServer(reason.getString());
        }
    }

    private static final class ClientContext extends Context {

        private final FMLNetworkEvent.ClientCustomPacketEvent event;

        ClientContext(FMLNetworkEvent.ClientCustomPacketEvent event) {
            this.event = event;
        }

        @Override
        public EntityPlayer player() {
            return Minecraft.getMinecraft().thePlayer;
        }

        @Override
        public PacketFlow flow() {
            return PacketFlow.CLIENTBOUND;
        }

        @Override
        public void reply(CustomPacketPayload payload) {
            PacketDistributor.sendToServer(payload);
        }

        @Override
        public void disconnect(Component reason) {
            event.manager.closeChannel(reason.toChat());
        }
    }
}
