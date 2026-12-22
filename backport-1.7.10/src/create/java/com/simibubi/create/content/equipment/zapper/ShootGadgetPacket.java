package com.simibubi.create.content.equipment.zapper;

import net.createmod.catnip.net.base.ClientboundPacketPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.phys.Vec3;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class ShootGadgetPacket implements ClientboundPacketPayload {
	protected final Vec3 location;
	protected final InteractionHand hand;
	protected final boolean self;

	public ShootGadgetPacket(Vec3 location, InteractionHand hand, boolean self) {
		this.location = location;
		this.hand = hand;
		this.self = self;
	}

	@SideOnly(Side.CLIENT)
	protected abstract void handleAdditional();

	@SideOnly(Side.CLIENT)
	protected abstract ShootableGadgetRenderHandler getHandler();

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		Entity renderViewEntity = Minecraft.getMinecraft()
				.getCameraEntity();
		if (renderViewEntity == null)
			return;
		if (renderViewEntity.position()
				.distanceTo(location) > 100)
			return;

		ShootableGadgetRenderHandler handler = getHandler();
		handleAdditional();
		if (self)
			handler.shoot(hand, location);
		else
			handler.playSound(hand, location);
	}
}
