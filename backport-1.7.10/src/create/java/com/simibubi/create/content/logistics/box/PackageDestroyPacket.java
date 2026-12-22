package com.simibubi.create.content.logistics.box;

import com.simibubi.create.AllPackets;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecs;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.particles.ItemParticleOption;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.Vec3;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record PackageDestroyPacket(Vec3 location, ItemStack box) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, PackageDestroyPacket> STREAM_CODEC = StreamCodec.composite(
		CatnipStreamCodecs.VEC3, PackageDestroyPacket::location,
		ItemStack.STREAM_CODEC, PackageDestroyPacket::box,
		PackageDestroyPacket::new
	);

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.PACKAGE_DESTROYED;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		WorldClient level = Minecraft.getMinecraft().theWorld;
		Vec3 motion = VecHelper.offsetRandomly(Vec3.ZERO, level.rand, .125f);
		Vec3 pos = location.add(motion.scale(4));
		level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, box), pos.x, pos.y,
			pos.z, motion.x, motion.y, motion.z);
	}
}
