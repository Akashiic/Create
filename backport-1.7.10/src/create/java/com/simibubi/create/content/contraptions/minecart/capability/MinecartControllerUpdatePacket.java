package com.simibubi.create.content.contraptions.minecart.capability;

import javax.annotation.Nullable;

import com.simibubi.create.AllAttachmentTypes;
import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.Entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record MinecartControllerUpdatePacket(int entityId, NBTTagCompound nbt) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, MinecartControllerUpdatePacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.INT, MinecartControllerUpdatePacket::entityId,
			CatnipStreamCodecBuilders.nullable(ByteBufCodecs.COMPOUND_TAG), MinecartControllerUpdatePacket::nbt,
			MinecartControllerUpdatePacket::new
	);

	public MinecartControllerUpdatePacket(MinecartController controller) {
		this(controller.cart().getId(), controller.isEmpty() ? null : controller.serializeNBT());
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		Entity entityByID = ((net.minecraft.client.multiplayer.WorldClient) player.worldObj).getEntity(entityId);
		if (entityByID == null)
			return;
		if (entityByID.hasData(AllAttachmentTypes.MINECART_CONTROLLER)) {
			if (nbt == null) {
				entityByID.removeData(AllAttachmentTypes.MINECART_CONTROLLER);
			} else {
				MinecartController controller = entityByID.getData(AllAttachmentTypes.MINECART_CONTROLLER);
				controller.deserializeNBT(nbt);
			}
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.MINECART_CONTROLLER;
	}
}
