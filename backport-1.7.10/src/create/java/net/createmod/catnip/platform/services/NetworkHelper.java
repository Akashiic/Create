package net.createmod.catnip.platform.services;

import net.createmod.catnip.annotations.ClientOnly;
import net.createmod.catnip.net.base.CatnipPacketRegistry;
import net.createmod.catnip.net.packets.ClientboundSimpleActionPacket;
import com.akashic.modern.core.Vec3i;
import com.akashic.modern.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.level.ChunkPos;
import com.akashic.modern.world.phys.Vec3;

public interface NetworkHelper {
	void registerPackets(CatnipPacketRegistry packetRegistry);

	@ClientOnly
	void sendToServer(CustomPacketPayload payload);

	void sendToClient(EntityPlayerMP player, CustomPacketPayload payload);

	default void sendToClients(Iterable<EntityPlayerMP> players, CustomPacketPayload payload) {
		for (EntityPlayerMP player : players) {
			sendToClient(player, payload);
		}
	}

	void sendToAllClients(CustomPacketPayload payload);

	void sendToClientsTrackingAndSelf(Entity entity, CustomPacketPayload payload);

	void sendToClientsTrackingEntity(Entity entity, CustomPacketPayload payload);

	void sendToClientsTrackingChunk(WorldServer serverLevel, ChunkPos chunk, CustomPacketPayload payload);

	void sendToClientsAround(WorldServer serverLevel, Vec3 pos, double radius, CustomPacketPayload payload);

	default void sendToClientsAround(WorldServer serverLevel, Vec3i pos, double radius, CustomPacketPayload payload) {
		sendToClientsAround(serverLevel, new Vec3(pos.getX(), pos.getY(), pos.getZ()), radius, payload);
	}

	default void simpleActionToClient(EntityPlayerMP player, String action, String value) {
		sendToClient(player, new ClientboundSimpleActionPacket(action, value));
	}
}
