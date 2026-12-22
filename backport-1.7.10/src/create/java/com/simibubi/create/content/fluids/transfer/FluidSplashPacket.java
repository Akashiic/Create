package com.simibubi.create.content.fluids.transfer;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.fluids.FluidFX;
import net.createmod.catnip.net.base.ClientboundPacketPayload;

import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.world.phys.Vec3;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforge.fluids.FluidStack;

public record FluidSplashPacket(BlockPos pos, FluidStack fluid) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, FluidSplashPacket> STREAM_CODEC = StreamCodec.composite(
	        BlockPos.STREAM_CODEC, FluidSplashPacket::pos,
			FluidStack.OPTIONAL_STREAM_CODEC, FluidSplashPacket::fluid,
	        FluidSplashPacket::new
	);

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		if (player.position().distanceTo(new Vec3(pos.getX(), pos.getY(), pos.getZ())) > 100)
			return;
		FluidFX.splash(pos, fluid);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.FLUID_SPLASH;
	}
}
