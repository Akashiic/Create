package com.simibubi.create.content.logistics.packagerLink;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.world.WorldServer;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record WiFiEffectPacket(BlockPos pos) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, WiFiEffectPacket> STREAM_CODEC = BlockPos.STREAM_CODEC
		.map(WiFiEffectPacket::new, WiFiEffectPacket::pos);

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.PACKAGER_LINK_EFFECT;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		TileEntity blockEntity = Minecraft.getMinecraft().theWorld.getBlockEntity(pos);
			if (blockEntity instanceof PackagerLinkBlockEntity plbe)
				plbe.playEffect();
			if (blockEntity instanceof StockTickerBlockEntity plbe)
				plbe.playEffect();
	}

	public static void send(World level, BlockPos pos) {
		if (level instanceof WorldServer serverLevel)
			CatnipServices.NETWORK.sendToClientsAround(serverLevel, pos, 32, new WiFiEffectPacket(pos));
	}
}
