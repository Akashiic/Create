package net.createmod.catnip.platform;

import net.createmod.catnip.net.base.CatnipPacketRegistry;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.createmod.catnip.platform.services.NetworkHelper;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.level.ChunkPos;
import com.akashic.modern.world.phys.Vec3;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforged.fml.ModContainer;
import com.akashic.modern.neoforged.fml.ModList;
import com.akashic.modern.neoforge.network.PacketDistributor;
import com.akashic.modern.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.akashic.modern.neoforge.network.registration.PayloadRegistrar;


public class NeoForgeNetworkHelper implements NetworkHelper {
	@Override
	public void registerPackets(CatnipPacketRegistry packetRegistry) {
		ModContainer container = ModList.get().getModContainerById(packetRegistry.modId).orElseThrow();
		container.getEventBus().addListener((RegisterPayloadHandlersEvent e) -> {
			PayloadRegistrar registrar = e.registrar(packetRegistry.networkVersion);

			for (CatnipPacketRegistry.PacketType<?> type : packetRegistry.packetsView) {
				boolean clientbound = ClientboundPacketPayload.class.isAssignableFrom(type.clazz());
				boolean serverbound = ServerboundPacketPayload.class.isAssignableFrom(type.clazz());
				if (clientbound && serverbound) {
					throw new IllegalStateException("Packet class is both clientbound and serverbound: " + type.clazz());
				} else if (clientbound) {
					CatnipPacketRegistry.PacketType<ClientboundPacketPayload> casted = (CatnipPacketRegistry.PacketType<ClientboundPacketPayload>) type;
						registrar.playToClient(casted.type(), casted.codec(), (payload, ctx) -> {
							ctx.enqueueWork(() -> {
								payload.handleInternal(ctx.player());
							});
						});
				} else if (serverbound) {
					CatnipPacketRegistry.PacketType<ServerboundPacketPayload> casted = (CatnipPacketRegistry.PacketType<ServerboundPacketPayload>) type;
					registrar.playToServer(casted.type(), casted.codec(), (payload, ctx) -> {
						ctx.enqueueWork(() -> {
							payload.handle((EntityPlayerMP) ctx.player());
						});
					});
				}
			}
		});
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void sendToServer(CustomPacketPayload payload) {
		PacketDistributor.sendToServer(payload);
	}

	@Override
	public void sendToClient(EntityPlayerMP player, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayer(player, payload);
	}

	@Override
	public void sendToAllClients(CustomPacketPayload payload) {
		PacketDistributor.sendToAllPlayers(payload);
	}

	@Override
	public void sendToClientsTrackingAndSelf(Entity entity, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, payload);
	}

	@Override
	public void sendToClientsTrackingEntity(Entity entity, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
	}

	@Override
	public void sendToClientsTrackingChunk(WorldServer serverLevel, ChunkPos chunk, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingChunk(serverLevel, chunk, payload);
	}

	@Override
	public void sendToClientsAround(WorldServer serverLevel, Vec3 pos, double radius, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersNear(serverLevel, null, pos.x(), pos.y(), pos.z(), radius, payload);
	}
}
