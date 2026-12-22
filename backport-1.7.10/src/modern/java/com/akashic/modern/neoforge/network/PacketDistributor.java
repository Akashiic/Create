package com.akashic.modern.neoforge.network;

import java.util.List;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerManager;
import net.minecraft.world.WorldServer;

import com.akashic.modern.neoforge.internal.PayloadChannel;
import com.akashic.modern.network.protocol.PacketFlow;
import com.akashic.modern.network.protocol.common.custom.CustomPacketPayload;
import com.akashic.modern.world.level.ChunkPos;

/** Manda pacotes do port a quem interessa. */
public final class PacketDistributor {

    private PacketDistributor() {}

    public static void sendToServer(CustomPacketPayload payload, CustomPacketPayload... more) {
        for (Packet packet : PayloadChannel.encode(PacketFlow.SERVERBOUND, payload, more))
            PayloadChannel.sendToServer(packet);
    }

    public static void sendToPlayer(EntityPlayerMP player, CustomPacketPayload payload, CustomPacketPayload... more) {
        send(PayloadChannel.encode(PacketFlow.CLIENTBOUND, payload, more), player);
    }

    public static void sendToPlayersInDimension(WorldServer level, CustomPacketPayload payload,
        CustomPacketPayload... more) {
        sendTo(level.playerEntities, player -> true, payload, more);
    }

    /** @param excluded quem não recebe, ou {@code null} */
    public static void sendToPlayersNear(WorldServer level, @Nullable EntityPlayerMP excluded, double x, double y,
        double z, double radius, CustomPacketPayload payload, CustomPacketPayload... more) {
        sendTo(
            level.playerEntities,
            player -> player != excluded && square(player.posX - x) + square(player.posY - y) + square(player.posZ - z)
                < radius * radius,
            payload,
            more);
    }

    private static double square(double distance) {
        return distance * distance;
    }

    public static void sendToAllPlayers(CustomPacketPayload payload, CustomPacketPayload... more) {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) throw new IllegalStateException("Só o servidor manda pacotes a todos os jogadores");
        sendTo(server.getConfigurationManager().playerEntityList, player -> true, payload, more);
    }

    /** A própria entidade, se for um jogador, não recebe. */
    public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload,
        CustomPacketPayload... more) {
        if (!(entity.worldObj instanceof WorldServer level))
            throw new IllegalStateException("Só o servidor manda pacotes a quem vê uma entidade");
        for (Packet packet : PayloadChannel.encode(PacketFlow.CLIENTBOUND, payload, more)) level.getEntityTracker()
            .func_151247_a(entity, packet);
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload,
        CustomPacketPayload... more) {
        if (!(entity.worldObj instanceof WorldServer level))
            throw new IllegalStateException("Só o servidor manda pacotes a quem vê uma entidade");
        for (Packet packet : PayloadChannel.encode(PacketFlow.CLIENTBOUND, payload, more)) level.getEntityTracker()
            .func_151248_b(entity, packet);
    }

    public static void sendToPlayersTrackingChunk(WorldServer level, ChunkPos chunk, CustomPacketPayload payload,
        CustomPacketPayload... more) {
        PlayerManager watchers = level.getPlayerManager();
        sendTo(
            level.playerEntities,
            player -> watchers.isPlayerWatchingChunk(player, chunk.x, chunk.z),
            payload,
            more);
    }

    private static void sendTo(List<? extends EntityPlayer> players, Predicate<EntityPlayerMP> filter,
        CustomPacketPayload payload, CustomPacketPayload... more) {
        List<Packet> packets = null;
        for (EntityPlayer player : players) {
            if (!(player instanceof EntityPlayerMP server) || !filter.test(server)) continue;
            if (packets == null) packets = PayloadChannel.encode(PacketFlow.CLIENTBOUND, payload, more);
            send(packets, server);
        }
    }

    private static void send(List<Packet> packets, EntityPlayerMP player) {
        // Os jogadores de mentira dos outros mods nem sempre têm conexão.
        if (player.playerNetServerHandler == null) return;
        for (Packet packet : packets) player.playerNetServerHandler.sendPacket(packet);
    }
}
